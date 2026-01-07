package guru.springframework.sfgpetclinic.controllers;

import guru.springframework.sfgpetclinic.fauxspring.BindingResult;
import guru.springframework.sfgpetclinic.model.Owner;
import guru.springframework.sfgpetclinic.services.OwnerService;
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

//    ANOTHER WAY OF DECLARING ARGUMENT CAPTOR
//    @Captor
//    ArgumentCaptor<String> stringArgumentCaptor;

    @Test
    void processFindFormWildcardString() {

        // given
        BindingResult bindingResult = mock(BindingResult.class);
        Owner owner = new Owner(1L, "Joe", "Buck");
        List<Owner> ownerList = new ArrayList<>();

        final ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        given(ownerService.findAllByLastNameLike(captor.capture())).willReturn(ownerList);

        // when
        String result = controller.processFindForm(owner, bindingResult, null);

        // then
        assertThat("%Buck%").isEqualToIgnoringCase(captor.getValue());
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