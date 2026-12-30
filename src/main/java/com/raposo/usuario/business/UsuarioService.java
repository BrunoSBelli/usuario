package com.raposo.usuario.business;

import com.raposo.usuario.business.DTO.request.EnderecoDTORequest;
import com.raposo.usuario.business.DTO.request.TelefoneDTORequest;
import com.raposo.usuario.business.DTO.request.UsuarioDTORequest;
import com.raposo.usuario.business.DTO.response.EnderecoDTOResponse;
import com.raposo.usuario.business.DTO.response.TelefoneDTOResponse;
import com.raposo.usuario.business.DTO.response.UsuarioDTOResponse;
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
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioConverter usuarioConverter;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private EnderecoRepository enderecoRepository;
    private TelefoneRepository telefoneRepository;
    private final AuthenticationManager authenticationManager;



    public UsuarioDTOResponse salvaUsuario(UsuarioDTORequest usuarioDTORequest) {
        emailExiste(usuarioDTORequest.getEmail());
        usuarioDTORequest.setSenha(passwordEncoder.encode(usuarioDTORequest.getSenha()));
        Usuario usuario = usuarioConverter.paraUsuario(usuarioDTORequest);
        usuario = usuarioRepository.save(usuario);
        return usuarioConverter.paraUsuarioDTO(usuario);
    }

    public String autenticarUsuario(UsuarioDTORequest usuarioDTORequest){

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(usuarioDTORequest.getEmail(), usuarioDTORequest.getSenha())
            );
            return "Bearer " + jwtUtil.generateToken(authentication.getName());
        } catch (BadCredentialsException | UsernameNotFoundException | AuthorizationDeniedException e) {
            throw new UnauthorizedException("Usuario ou senha inválidos", e.getCause());
        }




    }

    public boolean verificaEmailExistente(String email) {
        return usuarioRepository.existsByEmail(email);
    }

    public void emailExiste(String email) {
        try {
            boolean existe = verificaEmailExistente(email);
            if (existe) {
                throw new ConflictException("Email já cadastrado" + email);
            }
        } catch (ConflictException e) {
            throw new ConflictException("Email já cadastrado" + e.getCause());
        }
    }

    public UsuarioDTOResponse buscarUsuarioPorEmail(String email) {
        try {

            return usuarioConverter.paraUsuarioDTO(usuarioRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("Email não cadastrado " + email)));

        } catch (ResourceNotFoundException e) {
            throw new ResourceNotFoundException("Email não encotrado" + email);
        }

    }

    public void deletaUsuarioPorEmail(String email) {
        usuarioRepository.deleteByEmail(email);
    }


    public UsuarioDTOResponse atualizaDadosUsuario(String token, UsuarioDTORequest dto) {
        //Aqui buscamos email atraves do token, tirando obrigatoriedade de email
        String email = jwtUtil.extractUsername(token.substring(7));

        //verifica se foi alterado senha, caso sim ele encripta
        dto.setSenha(dto.getSenha() != null ? passwordEncoder.encode(dto.getSenha()) : null);


        //Aqui buscamos dados do Usuario no  banco
        Usuario usuarioEntity = usuarioRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("Email não localizado! " + email));

        //mesclou os dados que recebemos da requisicao DTO com os dados do BD
        Usuario usuario = usuarioConverter.updateUsuario(dto, usuarioEntity);


        //salvou os dados do usuario convertido e depois retornou com UsuarioDTO
        return usuarioConverter.paraUsuarioDTO(usuarioRepository.save(usuario));

    }

    public EnderecoDTOResponse atualizaEndereco(Long idEndereco, EnderecoDTORequest enderecoDTORequest) {

        Endereco entity = enderecoRepository.findById(idEndereco).orElseThrow(() -> new ResourceNotFoundException("Id não encontrado! " + idEndereco));

        Endereco endereco = usuarioConverter.updateEndereco(enderecoDTORequest, entity);


        return usuarioConverter.paraEnderecoDTO(enderecoRepository.save(endereco));
    }

    public TelefoneDTOResponse atualizaTelefone(Long idTelefone, TelefoneDTORequest telefoneDTORequest) {

        Telefone entity = telefoneRepository.findById(idTelefone).orElseThrow(() -> new ResourceNotFoundException("Telefone não encontrado! " + idTelefone));

        Telefone telefone = usuarioConverter.updateTelefone(telefoneDTORequest, entity);

        return usuarioConverter.paraTelefoneDTO(telefoneRepository.save(telefone));

    }

    public EnderecoDTOResponse cadastraEndereco(String token, EnderecoDTORequest dto) {
        String email = jwtUtil.extractUsername(token.substring(7));

        Usuario usuario = usuarioRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("Email não localizado! " + email));

        Endereco endereco = usuarioConverter.paraEnderecoEntity(dto, usuario.getId());

        return usuarioConverter.paraEnderecoDTO(enderecoRepository.save(endereco));

    }

    public TelefoneDTOResponse cadastraTelefone(String token, TelefoneDTORequest dto) {
        String email = jwtUtil.extractUsername(token.substring(7));

        Usuario usuario = usuarioRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("Email não localizado! " + email));

        Telefone telefone = usuarioConverter.paraTelefoneEntity(dto, usuario.getId());

        return usuarioConverter.paraTelefoneDTO(telefoneRepository.save(telefone));

    }


}
