package com.leonardorigheto.usuario.business;

import com.leonardorigheto.usuario.business.converter.UsuarioConverter;
import com.leonardorigheto.usuario.business.dto.UsuarioDTO;
import com.leonardorigheto.usuario.infrastructure.entity.Usuario;
import com.leonardorigheto.usuario.infrastructure.exceptions.ConflictException;
import com.leonardorigheto.usuario.infrastructure.exceptions.ResourceNotFoundException;
import com.leonardorigheto.usuario.infrastructure.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioConverter usuarioConverter;
    private final PasswordEncoder passwordEncoder;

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

    public Usuario buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email).orElseThrow(
                () -> new ResourceNotFoundException("E-mail não encontrado: " + email));
    }

    public void deletarUsuario(String email) {
        usuarioRepository.deleteByEmail(email);
    }


}
