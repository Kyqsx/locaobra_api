package com.locaobra.service;

import com.locaobra.config.JwtService;
import com.locaobra.dto.request.LoginRequest;
import com.locaobra.dto.response.LoginResponse;
import com.locaobra.entity.Usuario;
import com.locaobra.exception.BusinessException;
import com.locaobra.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.locaobra.dto.request.SignupRequest;
import com.locaobra.enums.TipoUsuario;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public void signup(SignupRequest request) {
        // 1. Verificar se o login já existe para evitar duplicidade
        if (usuarioRepository.findByLogin(request.getLogin()).isPresent()) {
            throw new RuntimeException("Erro: Este login já está em uso!");
        }

        // 2. Criar a nova entidade de usuário
        Usuario novoUsuario = new Usuario();
        novoUsuario.setNome(request.getNome());
        novoUsuario.setLogin(request.getLogin());
        
        try {
            novoUsuario.setTipo(TipoUsuario.valueOf(request.getTipo().toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Erro: Tipo de usuário inválido!");
        }
        // 3. CRIPTOGRAFAR a senha antes de salvar
        String senhaCriptografada = passwordEncoder.encode(request.getSenha());
        novoUsuario.setSenha(senhaCriptografada);

        // 4. Salvar no banco de dados
        usuarioRepository.save(novoUsuario);
    }

    public LoginResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByLogin(request.getLogin())
                .orElseThrow(() -> new BusinessException("Login ou senha inválidos"));

        if (!usuario.getAtivo()) {
            throw new BusinessException("Usuário inativo. Contate o administrador.");
        }

        if (!passwordEncoder.matches(request.getSenha(), usuario.getSenha())) {
            throw new BusinessException("Login ou senha inválidos");
        }

        String token = jwtService.generateToken(usuario.getLogin(), usuario.getTipo().name());

        return new LoginResponse(token, usuario.getLogin(), usuario.getNome(), usuario.getTipo());
    }
}
