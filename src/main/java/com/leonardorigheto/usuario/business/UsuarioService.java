package com.leonardorigheto.usuario.business;

import com.leonardorigheto.usuario.business.converter.UsuarioConverter;
import com.leonardorigheto.usuario.business.dto.EnderecoDTO;
import com.leonardorigheto.usuario.business.dto.TelefoneDTO;
import com.leonardorigheto.usuario.business.dto.UsuarioDTO;
import com.leonardorigheto.usuario.infrastructure.entity.Endereco;
import com.leonardorigheto.usuario.infrastructure.entity.Telefone;
import com.leonardorigheto.usuario.infrastructure.entity.Usuario;
import com.leonardorigheto.usuario.infrastructure.exceptions.ConflictException;
import com.leonardorigheto.usuario.infrastructure.exceptions.ResourceNotFoundException;
import com.leonardorigheto.usuario.infrastructure.repository.EnderecoRepository;
import com.leonardorigheto.usuario.infrastructure.repository.TelefoneRepository;
import com.leonardorigheto.usuario.infrastructure.repository.UsuarioRepository;
import com.leonardorigheto.usuario.infrastructure.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioConverter usuarioConverter;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final EnderecoRepository enderecoRepository;
    private final TelefoneRepository telefoneRepository;

    public UsuarioDTO salvaUsuario(UsuarioDTO usuarioDTO) {
        emailExiste(usuarioDTO.getEmail());
        usuarioDTO.setSenha(passwordEncoder.encode(usuarioDTO.getSenha()));
        Usuario usuario = usuarioConverter.paraUsuario(usuarioDTO);
        return usuarioConverter.paraUsuarioDTO(usuarioRepository.save(usuario));
    }

    public void emailExiste(String email) {
        try {
            boolean emailExiste = verificarEmailExiste(email);
            if (emailExiste) {
                throw new ConflictException("E-mail ja cadastrado" + email);
            }
        } catch (ConflictException e) {
            throw new ConflictException("E-mail ja cadastrado" + e.getCause());
        }
    }

    //Método exclusivo para chamar o método do repository, para facilitar a manutenção do código
    public boolean verificarEmailExiste(String email) {
        return usuarioRepository.existsByEmail(email);
    }

    public UsuarioDTO buscarPorEmail(String email) {
        try {
            return usuarioConverter.paraUsuarioDTO(usuarioRepository.findByEmail(email)
                    .orElseThrow(
                            () -> new ResourceNotFoundException("E-mail não encontrado: " + email)
                    )
            );
        } catch (ResourceNotFoundException e) {
            throw new ResourceNotFoundException("E-mail não encontrado " + email);
        }
    }


    public void deletarUsuario(String email) {
        usuarioRepository.deleteByEmail(email);
    }

    public UsuarioDTO atualizarDadosUsuario(String token, UsuarioDTO dto) {
        //Busca e-mail do usuario através do token (Retira a obrigatoriedade de passar o email na requisição)
        String email = jwtUtil.extrairEmailDoToken(token.substring(7));

        //Criptografia de senha
        dto.setSenha(dto.getSenha() != null ? passwordEncoder.encode(dto.getSenha()) : null);

        //Busca os dados do usuário no banco
        Usuario usuarioEntity = usuarioRepository.findByEmail(email).orElseThrow(() ->
                new ResourceNotFoundException("E-mail não encontrado"));


        //Mesclou os dados que recebemos na requisição DTO com os dados do banco
        Usuario usuario = usuarioConverter.updateUsuario(dto, usuarioEntity);

        //Salvou os dados do usuario convertido e depois pegou o retorno e converteu para UsuarioDTO
        return usuarioConverter.paraUsuarioDTO(usuarioRepository.save(usuario));

    }

    public EnderecoDTO atualizarEndereco(Long idEndereco, EnderecoDTO enderecoDTO) {

        Endereco entity = enderecoRepository.findById(idEndereco).orElseThrow(() ->
                new ResourceNotFoundException("ID Não encontrado" + idEndereco));


        Endereco endereco = usuarioConverter.updateEndereco(enderecoDTO, entity);

        return usuarioConverter.paraEnderecoDto(enderecoRepository.save(endereco));
    }

    public TelefoneDTO atualizaTelefone(Long idTelefone, TelefoneDTO dto) {
        Telefone entity = telefoneRepository.findById(idTelefone).orElseThrow(() ->
                new ResourceNotFoundException("Telefone não encontrado" + idTelefone));

        Telefone telefone = usuarioConverter.updateTelefone(dto, entity);

        return usuarioConverter.paraTelefoneDTO(telefoneRepository.save(telefone));

    }

    public EnderecoDTO cadastraEndereco(String token, EnderecoDTO dto) {
        String email = jwtUtil.extrairEmailDoToken(token.substring(7));
        Usuario usuario = usuarioRepository.findByEmail(email).orElseThrow(() ->
                new ResourceNotFoundException("Email não encontrado" + email));

        Endereco endereco = usuarioConverter.paraEnderecoEntity(dto, usuario.getId());
        Endereco enderecoEntity = enderecoRepository.save(endereco);
        return usuarioConverter.paraEnderecoDto(enderecoEntity);
    }

    public TelefoneDTO cadastrarTelefone(String token, TelefoneDTO dto) {
        String email = jwtUtil.extrairEmailDoToken(token.substring(7));
        Usuario usuario = usuarioRepository.findByEmail(email).orElseThrow(() ->
                new ResourceNotFoundException("Email não encontrado" + email));

        Telefone telefone = usuarioConverter.paraTelefoneEntity(dto, usuario.getId());
        return usuarioConverter.paraTelefoneDTO(telefoneRepository.save(telefone));
    }


}
