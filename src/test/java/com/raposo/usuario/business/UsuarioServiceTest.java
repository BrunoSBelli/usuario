package com.raposo.usuario.business;

import com.raposo.usuario.business.DTO.request.*;
import com.raposo.usuario.business.DTO.response.*;
import com.raposo.usuario.business.converter.UsuarioConverter;
import com.raposo.usuario.infrastructure.entity.Endereco;
import com.raposo.usuario.infrastructure.entity.Telefone;
import com.raposo.usuario.infrastructure.entity.Usuario;
import com.raposo.usuario.infrastructure.exceptions.ConflictException;
import com.raposo.usuario.infrastructure.exceptions.ResourceNotFoundException;
import com.raposo.usuario.infrastructure.exceptions.UnauthorizedException;
import com.raposo.usuario.infrastructure.repository.EnderecoRepository;
import com.raposo.usuario.infrastructure.repository.TelefoneRepository;
import com.raposo.usuario.infrastructure.repository.UsuarioRepository;
import com.raposo.usuario.infrastructure.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UsuarioServiceTest {

    @InjectMocks
    private UsuarioService usuarioService;

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private UsuarioConverter usuarioConverter;
    @Mock
    private EnderecoRepository enderecoRepository;
    @Mock
    private TelefoneRepository telefoneRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtUtil jwtUtil;


    Usuario usuarioEntity;
    Endereco enderecoEntity;
    Telefone telefoneEntity;
    UsuarioDTORequest usuarioDTORequest;
    UsuarioDTOResponse usuarioDTOResponse;
    EnderecoDTORequest enderecoDTORequest;
    EnderecoDTOResponse enderecoDTOResponse;
    TelefoneDTORequest telefoneDTORequest;
    TelefoneDTOResponse telefoneDTOResponse;

    @BeforeEach
    public void setup() {

        usuarioEntity = Usuario.builder().id(1L).nome("Usuario").email("usuario@email.com").senha("123455").enderecos(null).telefones(null).build();
        enderecoEntity = Endereco.builder().rua("dos bobos").numero(90L).complemento("perto da casa").cidade("Arajá").estado("PR").cep("89295000").build();
        telefoneEntity = Telefone.builder().numero("12345678").ddd("45").build();

        usuarioDTORequest = UsuarioDTORequestFixture.build("Usuario", "usuario@email.com", "123455", null, null);
        enderecoDTORequest = EnderecoDTORequestFixture.build("dos bobos", 90L, "perto da casa", "Arajá", "PR", "89295000");
        telefoneDTORequest = TelefoneDTORequestFixture.build("12345678", "45");

        usuarioDTOResponse = UsuarioDTOResponseFixture.build("Usuario", "usuario@email.com", "123455", null, null);
        enderecoDTOResponse = EnderecoDTOResponseFixture.build(1L, "dos bobos", 90L, "perto da casa", "Arajá", "PR", "89295000");
        telefoneDTOResponse = TelefoneDTOResponseFixture.build(1L, "12345678", "45");


    }

    @Test
    void deveSalvarUsuario() {
        when(passwordEncoder.encode("123455")).thenReturn("senha-criptografada");
        when(usuarioConverter.paraUsuario(usuarioDTORequest)).thenReturn(usuarioEntity);
        when(usuarioRepository.save(usuarioEntity)).thenReturn(usuarioEntity); //Quando chamado passando a Entity, esperamos ela mesma
        when(usuarioConverter.paraUsuarioDTO(usuarioEntity)).thenReturn(usuarioDTOResponse);


        UsuarioDTOResponse dtoResponse = usuarioService.salvaUsuario(usuarioDTORequest);

        assertEquals(usuarioDTOResponse, dtoResponse);
        verify(usuarioRepository).existsByEmail("usuario@email.com");
        verify(usuarioRepository).save(usuarioEntity); // Verificar se foi chamado apenas uma vez
        verifyNoMoreInteractions(usuarioRepository); // Verificar se não teve mais nenhuma interação com o Repository
    }

    @Test
    void deveRetornarTokenQuandoCredenciaisForemValidas() {
        Authentication authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn("usuario@email.com");
        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(jwtUtil.generateToken("usuario@email.com")).thenReturn("token-falso");

        String token = usuarioService.autenticarUsuario(usuarioDTORequest);

        assertEquals("Bearer token-falso", token);
    }

    @Test
    void deveLancarExcessaoQuandoSenhaforInvalida() {
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("senha errada"));

        assertThrows(//usado para verificar erros
                UnauthorizedException.class, //erro esperado
                () -> usuarioService.autenticarUsuario(usuarioDTORequest)); // o que vai causar o erro.

        verifyNoInteractions(jwtUtil); // login falhou: não pode gerar token


    }

    @Test
    void naodeveSalvasrUsuarioComEMailJáCadastrado() {
        when(usuarioRepository.existsByEmail("usuario@email.com")).thenReturn(true);

        assertThrows(ConflictException.class, () -> usuarioService.salvaUsuario(usuarioDTORequest));


        verify(usuarioRepository, never()).save(any()); //não pode salvar de maneira nenhuma
        verifyNoInteractions(passwordEncoder); //Nem chega a salvar
    }

    @Test
    void deveAtualizaDadosUsuarioComSenhaCriptografada() {

        when(jwtUtil.extractUsername("token-falso")).thenReturn("usuario@email.com");
        when(passwordEncoder.encode("123455")).thenReturn("senha-criptografada");
        when(usuarioRepository.findByEmail("usuario@email.com")).thenReturn(Optional.of(usuarioEntity));
        when(usuarioConverter.updateUsuario(usuarioDTORequest, usuarioEntity)).thenReturn(usuarioEntity);
        when(usuarioRepository.save(usuarioEntity)).thenReturn(usuarioEntity);
        when(usuarioConverter.paraUsuarioDTO(usuarioEntity)).thenReturn(usuarioDTOResponse);

        UsuarioDTOResponse resultado = usuarioService.atualizaDadosUsuario("Bearer token-falso", usuarioDTORequest);

        assertEquals(usuarioDTOResponse, resultado);
        assertEquals("senha-criptografada", usuarioDTORequest.getSenha());
        verify(usuarioRepository).save(usuarioEntity);

    }

    @Test
    void deveAtualizarDadosUsuarioSemAlterarSenha() {

        usuarioDTORequest.setSenha(null);

        when(jwtUtil.extractUsername("token-falso")).thenReturn("usuario@email.com");
        when(usuarioRepository.findByEmail("usuario@email.com")).thenReturn(Optional.of(usuarioEntity));
        when(usuarioConverter.updateUsuario(usuarioDTORequest, usuarioEntity)).thenReturn(usuarioEntity);
        when(usuarioRepository.save(usuarioEntity)).thenReturn(usuarioEntity);
        when(usuarioConverter.paraUsuarioDTO(usuarioEntity)).thenReturn(usuarioDTOResponse);


        UsuarioDTOResponse resultado = usuarioService.atualizaDadosUsuario("Bearer token-falso", usuarioDTORequest);


        assertEquals(usuarioDTOResponse, resultado);
        verifyNoInteractions(passwordEncoder); // não pode ter sido chamado
    }

    @Test
    void naoDeveAtualizarQuandoUsuarioNaoExiste() {

        when(jwtUtil.extractUsername("token-falso")).thenReturn("usuario@email.com");
        when(usuarioRepository.findByEmail("usuario@email.com")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> usuarioService.atualizaDadosUsuario("Bearer token-falso", usuarioDTORequest));


        verify(usuarioRepository, never()).save(any()); // não pode salvar nada

    }

    @Test
    void deveCadastrarEndereco() {
        when(jwtUtil.extractUsername("token-falso")).thenReturn("usuario@email.com");
        when(usuarioRepository.findByEmail("usuario@email.com")).thenReturn(Optional.of(usuarioEntity));
        when(usuarioConverter.paraEnderecoEntity(enderecoDTORequest, usuarioEntity.getId())).thenReturn(enderecoEntity);
        when(enderecoRepository.save(enderecoEntity)).thenReturn(enderecoEntity);
        when(usuarioConverter.paraEnderecoDTO(enderecoEntity)).thenReturn(enderecoDTOResponse);

        EnderecoDTOResponse resultado = usuarioService.cadastraEndereco("Bearer token-falso", enderecoDTORequest);


        assertEquals(enderecoDTOResponse, resultado);
        verify(enderecoRepository).save(enderecoEntity);

    }

    @Test
    void naoDeveCadastrarEnderecoQuandoUsuarioNaoExiste() {
        when(jwtUtil.extractUsername("token-falso")).thenReturn("usuario@email.com");
        when(usuarioRepository.findByEmail("usuario@email.com")).thenReturn(Optional.empty());


        assertThrows(ResourceNotFoundException.class, () -> usuarioService.cadastraEndereco("Bearer token-falso", enderecoDTORequest));

        verify(enderecoRepository, never()).save(any()); // não pode salvar nada

    }

    @Test
    void deveCadastrarTelefone() {
        when(jwtUtil.extractUsername("token-falso")).thenReturn("usuario@email.com");
        when(usuarioRepository.findByEmail("usuario@email.com")).thenReturn(Optional.of(usuarioEntity));
        when(usuarioConverter.paraTelefoneEntity(telefoneDTORequest, usuarioEntity.getId())).thenReturn(telefoneEntity);
        when(telefoneRepository.save(telefoneEntity)).thenReturn(telefoneEntity);
        when(usuarioConverter.paraTelefoneDTO(telefoneEntity)).thenReturn(telefoneDTOResponse);

        TelefoneDTOResponse resultado = usuarioService.cadastraTelefone("Bearer token-falso", telefoneDTORequest);


        assertEquals(telefoneDTOResponse, resultado);
        verify(telefoneRepository).save(telefoneEntity);

    }

    @Test
    void naoDeveCadastrarTelefoneQuandoUsuarioNaoExiste() {
        when(jwtUtil.extractUsername("token-falso")).thenReturn("usuario@email.com");
        when(usuarioRepository.findByEmail("usuario@email.com")).thenReturn(Optional.empty());


        assertThrows(ResourceNotFoundException.class, () -> usuarioService.cadastraTelefone("Bearer token-falso", telefoneDTORequest));

        verify(telefoneRepository, never()).save(any()); // não pode salvar nada

    }

    @Test
    void deveAtualizarEndereco() {
        when(enderecoRepository.findById(1L)).thenReturn(Optional.of(enderecoEntity));
        when(usuarioConverter.updateEndereco(enderecoDTORequest, enderecoEntity)).thenReturn(enderecoEntity);
        when(enderecoRepository.save(enderecoEntity)).thenReturn(enderecoEntity);
        when(usuarioConverter.paraEnderecoDTO(enderecoEntity)).thenReturn(enderecoDTOResponse);

        EnderecoDTOResponse resultado = usuarioService.atualizaEndereco(1L, enderecoDTORequest);

        assertEquals(enderecoDTOResponse, resultado);
        verify(enderecoRepository).save(enderecoEntity);

    }

    @Test
    void naoDeveAtualizarEnderecoQuandoIdNaoExiste() {
        when(enderecoRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> usuarioService.atualizaEndereco(1L, enderecoDTORequest));

        verify(enderecoRepository, never()).save(any()); // não pode salvar nada
    }

    @Test
    void deveAtualizarTelefone() {
        when(telefoneRepository.findById(1L)).thenReturn(Optional.of(telefoneEntity));
        when(usuarioConverter.updateTelefone(telefoneDTORequest, telefoneEntity)).thenReturn(telefoneEntity);
        when(telefoneRepository.save(telefoneEntity)).thenReturn(telefoneEntity);
        when(usuarioConverter.paraTelefoneDTO(telefoneEntity)).thenReturn(telefoneDTOResponse);

        TelefoneDTOResponse resultado = usuarioService.atualizaTelefone(1L, telefoneDTORequest);

        assertEquals(telefoneDTOResponse, resultado);
        verify(telefoneRepository).save(telefoneEntity);

    }

    @Test
    void naoDeveAtualizarTelefoneQuandoIdNaoExiste() {
        when(telefoneRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> usuarioService.atualizaTelefone(1L, telefoneDTORequest));

        verify(telefoneRepository, never()).save(any()); // não pode salvar nada
    }

    @Test
    void deveBuscarUsuarioPorEmail(){
        when(usuarioRepository.findByEmail("usuario@email.com")).thenReturn(Optional.of(usuarioEntity));
        when(usuarioConverter.paraUsuarioDTO(usuarioEntity)).thenReturn(usuarioDTOResponse);

        UsuarioDTOResponse resultado = usuarioService.buscarUsuarioPorEmail("usuario@email.com");

        assertEquals(usuarioDTOResponse,resultado);
        verify(usuarioRepository).findByEmail("usuario@email.com");

    }

    @Test
    void naoDeveBuscarUsuarioPorEmailQuandoNaoEncontradoEmail() {
        when(usuarioRepository.findByEmail("usuario@email.com")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> usuarioService.buscarUsuarioPorEmail("usuario@email.com"));

        verifyNoInteractions(usuarioConverter); //garantir que nada foi convertido
    }

    @Test
    void deveDeletarUsuarioPorEmail() {
        usuarioService.deletaUsuarioPorEmail("usuario@email.com"); // sem "when": o service não usa nenhum retorno

        verify(usuarioRepository).deleteByEmail("usuario@email.com");
    }

    @Test
    void deveVerificarSeEmailExiste() {
        when(usuarioRepository.existsByEmail("usuario@email.com")).thenReturn(true);

        boolean existe = usuarioService.verificaEmailExistente("usuario@email.com");

        assertTrue(existe);
        verify(usuarioRepository).existsByEmail("usuario@email.com");

    }



}
