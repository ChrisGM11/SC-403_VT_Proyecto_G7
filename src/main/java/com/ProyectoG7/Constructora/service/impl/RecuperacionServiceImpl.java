package com.ProyectoG7.Constructora.service.impl;

import com.ProyectoG7.Constructora.domain.Usuario;
import com.ProyectoG7.Constructora.repository.UsuarioRepository;
import com.ProyectoG7.Constructora.service.RecuperacionService;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecuperacionServiceImpl implements RecuperacionService {

    private static final Logger log = LoggerFactory.getLogger(RecuperacionServiceImpl.class);
    private static final int MINUTOS_VIGENCIA = 30;

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;
    private final MessageSource messageSource;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    @Value("${spring.mail.username:}")
    private String remitente;

    public RecuperacionServiceImpl(UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JavaMailSender mailSender,
            MessageSource messageSource) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
        this.messageSource = messageSource;
    }

    @Override
    @Transactional
    public void solicitarRecuperacion(String correo) {
        if (correo == null || correo.isBlank()) {
            return;
        }
        usuarioRepository.findByCorreo(correo.trim())
                .filter(Usuario::isActivo)
                .ifPresent(usuario -> {
                    usuario.setResetToken(UUID.randomUUID().toString());
                    usuario.setTokenExpiracion(LocalDateTime.now().plusMinutes(MINUTOS_VIGENCIA));
                    usuarioRepository.save(usuario);
                    enviarCorreo(usuario);
                });
    }

    @Override
    @Transactional(readOnly = true)
    public boolean tokenValido(String token) {
        return buscarVigente(token).isPresent();
    }

    @Override
    @Transactional
    public boolean restablecerPassword(String token, String nuevaPassword) {
        Optional<Usuario> opt = buscarVigente(token);
        if (opt.isEmpty()) {
            return false;
        }
        Usuario usuario = opt.get();
        usuario.setPassword(passwordEncoder.encode(nuevaPassword));
        usuario.setResetToken(null);
        usuario.setTokenExpiracion(null);
        usuarioRepository.save(usuario);
        return true;
    }

    private Optional<Usuario> buscarVigente(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        return usuarioRepository.findByResetToken(token)
                .filter(Usuario::isActivo)
                .filter(u -> u.getTokenExpiracion() != null
                        && u.getTokenExpiracion().isAfter(LocalDateTime.now()));
    }

    private void enviarCorreo(Usuario usuario) {
        try {
            var locale = LocaleContextHolder.getLocale();
            String enlace = baseUrl + "/restablecer?token=" + usuario.getResetToken();

            SimpleMailMessage mensaje = new SimpleMailMessage();
            if (!remitente.isBlank()) {
                mensaje.setFrom(remitente);
            }
            mensaje.setTo(usuario.getCorreo());
            mensaje.setSubject(messageSource.getMessage("mail.asunto", null, locale));
            mensaje.setText(messageSource.getMessage("mail.cuerpo",
                    new Object[]{usuario.getNombreCompleto(), enlace, MINUTOS_VIGENCIA}, locale));
            mailSender.send(mensaje);
        } catch (MailException e) {
            log.error("No se pudo enviar el correo de recuperación: {}", e.getMessage());
        }
    }
}