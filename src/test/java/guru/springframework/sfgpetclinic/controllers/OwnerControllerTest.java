package guru.springframework.sfgpetclinic.controllers;

import guru.springframework.sfgpetclinic.fauxspring.BindingResult;
import guru.springframework.sfgpetclinic.fauxspring.Model;
import guru.springframework.sfgpetclinic.model.Owner;
import guru.springframework.sfgpetclinic.services.OwnerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class OwnerControllerTest {

    private static final String REDIRECT_OWNERS_5 = "redirect:/owners/5";
    private static final String OWNERS_CREATE_OR_UPDATE_OWNER_FORM = "owners/createOrUpdateOwnerForm";

    @Mock
    OwnerService ownerService;

    @InjectMocks
    OwnerController controller;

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
        BindingResult bindingResult = mock(BindingResult.class);
        Owner owner = new Owner(1L, "Joe", "Buck");

        // when
        String result = controller.processFindForm(owner, bindingResult, null);

        // then
        assertThat("%Buck%").isEqualToIgnoringCase(stringArgumentCaptor.getValue());
        assertThat("redirect:/owners/1").isEqualToIgnoringCase(result);
    }

    @Test
    void processFindFormWildcardNotFound() {

        // given
        BindingResult bindingResult = mock(BindingResult.class);
        Owner owner = new Owner(1L, "Joe", "DontFindMe");

        // when
        String result = controller.processFindForm(owner, bindingResult, null);

        // then
        assertThat("%DontFindMe%").isEqualToIgnoringCase(stringArgumentCaptor.getValue());
        assertThat("owners/findOwners").isEqualToIgnoringCase(result);
    }

    @Test
    void processFindFormWildcardMultipleFound() {

        // given
        BindingResult bindingResult = mock(BindingResult.class);
        Model model = mock(Model.class);
        Owner owner = new Owner(1L, "Joe", "FindMultiple");

        // when
        String result = controller.processFindForm(owner, bindingResult, model);

        // then
        assertThat("%FindMultiple%").isEqualToIgnoringCase(stringArgumentCaptor.getValue());
        assertThat("owners/ownersList").isEqualToIgnoringCase(result);
    }

    @Test
    void processCreationFormNoErrors() {
        Owner owner = new Owner(5L, "Tom", "Hanks");
        BindingResult bindingResult = mock(BindingResult.class);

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
        BindingResult bindingResult = mock(BindingResult.class);

        when(bindingResult.hasErrors()).thenReturn(true);

        String result =  controller.processCreationForm(owner, bindingResult);

        verify(bindingResult).hasErrors();
        verify(ownerService, never()).save(any(Owner.class));
        assertEquals(OWNERS_CREATE_OR_UPDATE_OWNER_FORM, result);
    }
}