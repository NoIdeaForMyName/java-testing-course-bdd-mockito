package guru.springframework.sfgpetclinic.controllers;

import guru.springframework.sfgpetclinic.fauxspring.BindingResult;
import guru.springframework.sfgpetclinic.fauxspring.Model;
import guru.springframework.sfgpetclinic.model.Owner;
import guru.springframework.sfgpetclinic.services.OwnerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class OwnerControllerTest {

    private static final String REDIRECT_OWNERS_5 = "redirect:/owners/5";
    private static final String OWNERS_CREATE_OR_UPDATE_OWNER_FORM = "owners/createOrUpdateOwnerForm";

    @Mock(lenient = true)
    OwnerService ownerService;

    @InjectMocks
    OwnerController controller;

    @Mock
    BindingResult bindingResult;

    @Mock
    Model model;

    @Captor
    ArgumentCaptor<String> stringArgumentCaptor;

    @BeforeEach
    void setUp() {
        given(ownerService.findAllByLastNameLike(stringArgumentCaptor.capture()))
                .willAnswer(invocation -> {
                    List<Owner> ownerList = new ArrayList<>();

                    String name = invocation.getArgument(0);

                    switch (name) {
                        case "%Buck%":
                            ownerList.add(new Owner(1L, "Joe", "Buck"));
                            return ownerList;
                        case "%DontFindMe%":
                            return ownerList;
                        case "%FindMultiple%":
                            ownerList.add(new Owner(1L, "Joe", "Buck"));
                            ownerList.add(new Owner(2L, "Tom", "Black"));
                            return ownerList;
                    }
                    throw new RuntimeException("Invalid Argument");
                });
    }

    @Test
    void processFindFormWildcardStringAnnotation() {

        // given
        Owner owner = new Owner(1L, "Joe", "Buck");

        // when
        String result = controller.processFindForm(owner, bindingResult, null);

        // then
        assertThat("%Buck%").isEqualToIgnoringCase(stringArgumentCaptor.getValue());
        assertThat("redirect:/owners/1").isEqualToIgnoringCase(result);
        verifyZeroInteractions(model);
    }

    @Test
    void processFindFormWildcardNotFound() {

        // given
        Owner owner = new Owner(1L, "Joe", "DontFindMe");

        // when
        String result = controller.processFindForm(owner, bindingResult, null);

        verify(ownerService).findAllByLastNameLike(anyString());
        verifyNoMoreInteractions(ownerService);

        // then
        assertThat("%DontFindMe%").isEqualToIgnoringCase(stringArgumentCaptor.getValue());
        assertThat("owners/findOwners").isEqualToIgnoringCase(result);
        verifyZeroInteractions(model);
    }

    @Test
    void processFindFormWildcardMultipleFound() {

        // given
        Owner owner = new Owner(1L, "Joe", "FindMultiple");
        InOrder inOrder = inOrder(ownerService, model);

        // when
        String result = controller.processFindForm(owner, bindingResult, model);

        // then
        assertThat("%FindMultiple%").isEqualToIgnoringCase(stringArgumentCaptor.getValue());
        assertThat("owners/ownersList").isEqualToIgnoringCase(result);

        // inorder asserts
        inOrder.verify(ownerService).findAllByLastNameLike(anyString());
        inOrder.verify(model).addAttribute(anyString(), anyList());
        verifyNoMoreInteractions(model);
    }

    @Test
    void processCreationFormNoErrors() {
        Owner owner = new Owner(5L, "Tom", "Hanks");

        when(bindingResult.hasErrors()).thenReturn(false);
        when(ownerService.save(any(Owner.class))).thenReturn(owner);

        String result =  controller.processCreationForm(owner, bindingResult);

        verify(ownerService).save(any(Owner.class));
        verify(bindingResult).hasErrors();
        assertEquals(REDIRECT_OWNERS_5, result);
    }

    @Test
    void processCreationFormHasErrors() {
        Owner owner = new Owner(5L, "Tom", "Hanks");

        when(bindingResult.hasErrors()).thenReturn(true);

        String result =  controller.processCreationForm(owner, bindingResult);

        verify(bindingResult).hasErrors();
        verify(ownerService, never()).save(any(Owner.class));
        assertEquals(OWNERS_CREATE_OR_UPDATE_OWNER_FORM, result);
    }
}