package com.raposo.usuario.controller;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.raposo.usuario.business.DTO.request.*;
import com.raposo.usuario.business.DTO.response.*;
import com.raposo.usuario.business.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class UsuarioControllerTest {

    @InjectMocks
    UsuarioController usuarioController;
    @Mock
    UsuarioService usuarioService;
    private String url;
    private UsuarioDTORequest usuarioDTORequest;
    private UsuarioDTOResponse usuarioDTOResponse;
    private EnderecoDTORequest enderecoDTORequest;
    private EnderecoDTOResponse enderecoDTOResponse;
    private TelefoneDTORequest telefoneDTORequest;
    private TelefoneDTOResponse telefoneDTOResponse;
    private String usuarioJson;
    private String enderecoJson;
    private String telefoneJson;


    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setup() throws JsonProcessingException {
        mockMvc = MockMvcBuilders.standaloneSetup(usuarioController).alwaysDo(print()).build();
        url = "/usuario";
        usuarioDTORequest = UsuarioDTORequestFixture.build("Usuario", "usuario@email.com", "123455", null, null);
        enderecoDTORequest = EnderecoDTORequestFixture.build("dos bobos", 90L, "perto da casa", "Arajá", "PR", "89295000");
        telefoneDTORequest = TelefoneDTORequestFixture.build("12345678", "45");

        usuarioDTOResponse = UsuarioDTOResponseFixture.build("Usuario", "usuario@email.com", "123455", null, null);
        enderecoDTOResponse = EnderecoDTOResponseFixture.build(1L, "dos bobos", 90L, "perto da casa", "Arajá", "PR", "89295000");
        telefoneDTOResponse = TelefoneDTOResponseFixture.build(1L, "12345678", "45");
        usuarioJson = objectMapper.writeValueAsString(usuarioDTORequest);
        enderecoJson = objectMapper.writeValueAsString(enderecoDTORequest);
        telefoneJson = objectMapper.writeValueAsString(telefoneDTORequest);
    }

    @Test
    void deveSalvarDadosUsuario() throws Exception {
        when(usuarioService.salvaUsuario(any(UsuarioDTORequest.class))).thenReturn(usuarioDTOResponse);


        mockMvc.perform(post(url)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(usuarioJson)
                ).andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("usuario@email.com"));

        // o captor "fotografa" o objeto que o service recebeu
        ArgumentCaptor<UsuarioDTORequest> captor =
                ArgumentCaptor.forClass(UsuarioDTORequest.class);

        verify(usuarioService).salvaUsuario(captor.capture());
        assertEquals("usuario@email.com", captor.getValue().getEmail());
        verifyNoMoreInteractions(usuarioService);
    }

    @Test
    void naoDeveSalvarDadosUsuarioCasoJsonNulo() throws Exception {

        mockMvc.perform(post(url)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
        ).andExpect(status().isBadRequest());


        verifyNoInteractions(usuarioService);
    }

    @Test
    void deveBuscarUsuarioPorEmail() throws Exception {
        when(usuarioService.buscarUsuarioPorEmail("usuario@email.com")).thenReturn(usuarioDTOResponse);

        mockMvc.perform(get(url).param("email", "usuario@email.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(usuarioJson)
                ).andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("usuario@email.com"));

        verify(usuarioService).buscarUsuarioPorEmail("usuario@email.com");

    }

    @Test
    void deveDeletarUsuarioPorEmail() throws Exception {

        mockMvc.perform(delete(url + "/{email}", "usuario@email.com")).andExpect(status().isOk());

        verify(usuarioService).deletaUsuarioPorEmail("usuario@email.com");

    }

    @Test
    void deveAlterarDadosUsuario() throws Exception {
        when(usuarioService.atualizaDadosUsuario(eq("Bearer token-falso"), any(UsuarioDTORequest.class))).thenReturn(usuarioDTOResponse);


        mockMvc.perform(put(url)
                        .header("Authorization", "Bearer token-falso")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(usuarioJson)
                ).andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("usuario@email.com"));

        // o captor "fotografa" o objeto que o service recebeu
        ArgumentCaptor<UsuarioDTORequest> captor =
                ArgumentCaptor.forClass(UsuarioDTORequest.class);

        verify(usuarioService).atualizaDadosUsuario(eq("Bearer token-falso"), captor.capture());
        assertEquals("usuario@email.com", captor.getValue().getEmail());
        verifyNoMoreInteractions(usuarioService);
    }

    @Test
    void deveCadastrarEndereco() throws Exception {
        when(usuarioService.cadastraEndereco(eq("Bearer token-falso"), any(EnderecoDTORequest.class))).thenReturn(enderecoDTOResponse);


        mockMvc.perform(post(url + "/endereco")
                        .header("Authorization", "Bearer token-falso")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(enderecoJson)
                ).andExpect(status().isOk())
                .andExpect(jsonPath("$.rua").value("dos bobos"));

        // o captor "fotografa" o objeto que o service recebeu
        ArgumentCaptor<EnderecoDTORequest> captor =
                ArgumentCaptor.forClass(EnderecoDTORequest.class);

        verify(usuarioService).cadastraEndereco(eq("Bearer token-falso"), captor.capture());
        assertEquals("dos bobos", captor.getValue().getRua());
        verifyNoMoreInteractions(usuarioService);
    }

    @Test
    void deveCadastrarTelefone() throws Exception {
        when(usuarioService.cadastraTelefone(eq("Bearer token-falso"), any(TelefoneDTORequest.class))).thenReturn(telefoneDTOResponse);


        mockMvc.perform(post(url + "/telefone")
                        .header("Authorization", "Bearer token-falso")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(telefoneJson)
                ).andExpect(status().isOk())
                .andExpect(jsonPath("$.ddd").value("45")); // confere o que SAIU na resposta

        // o captor "fotografa" o objeto que o service recebeu
        ArgumentCaptor<TelefoneDTORequest> captor =
                ArgumentCaptor.forClass(TelefoneDTORequest.class);

        verify(usuarioService).cadastraTelefone(eq("Bearer token-falso"), captor.capture());
        assertEquals("45", captor.getValue().getDdd()); // confere o que CHEGOU no service
        verifyNoMoreInteractions(usuarioService);
    }

    @Test
    void deveAlterarDadosEndereco() throws Exception {
        when(usuarioService.atualizaEndereco(eq(1L), any(EnderecoDTORequest.class))).thenReturn(enderecoDTOResponse);


        mockMvc.perform(put(url + "/endereco")
                        .header("Authorization", "Bearer token-falso")
                        .param("id", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(enderecoJson)
                ).andExpect(status().isOk())
                .andExpect(jsonPath("$.rua").value("dos bobos"));

        // o captor "fotografa" o objeto que o service recebeu
        ArgumentCaptor<EnderecoDTORequest> captor =
                ArgumentCaptor.forClass(EnderecoDTORequest.class);

        verify(usuarioService).atualizaEndereco(eq(1L), captor.capture());
        assertEquals("dos bobos", captor.getValue().getRua());
        verifyNoMoreInteractions(usuarioService);
    }

    @Test
    void deveAlterarDadosTelefone() throws Exception {
        when(usuarioService.atualizaTelefone(eq(1L), any(TelefoneDTORequest.class))).thenReturn(telefoneDTOResponse);


        mockMvc.perform(put(url + "/telefone")
                        .header("Authorization", "Bearer token-falso")
                        .param("id", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(telefoneJson)
                ).andExpect(status().isOk())
                .andExpect(jsonPath("$.ddd").value("45")); // confere o que SAIU na resposta

        // o captor "fotografa" o objeto que o service recebeu
        ArgumentCaptor<TelefoneDTORequest> captor =
                ArgumentCaptor.forClass(TelefoneDTORequest.class);

        verify(usuarioService).atualizaTelefone(eq(1L), captor.capture());
        assertEquals("45", captor.getValue().getDdd()); // confere o que CHEGOU no service
        verifyNoMoreInteractions(usuarioService);
    }

    @Test
    void deveAutenticarUsuario() throws Exception {
        when(usuarioService.autenticarUsuario(any(UsuarioDTORequest.class))).thenReturn("Bearer token-falso");

        mockMvc.perform(post(url + "/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(usuarioJson)
        ).andExpect(status().isOk())
         .andExpect(content().string("Bearer token-falso"));

        verify(usuarioService).autenticarUsuario(any(UsuarioDTORequest.class));
    }


}
