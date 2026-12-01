package com.cfp.controlfinanciero.dto;

import com.cfp.controlfinanciero.domain.Usuario;

public record UsuarioRegistrado(Long id, String nombreCompleto, String correo, String cedula, String telefono) {
    public static UsuarioRegistrado de(Usuario usuario) {
        return new UsuarioRegistrado(usuario.getId(), usuario.getNombreCompleto(), usuario.getCorreo(),
                usuario.getCedula(), usuario.getTelefono());
    }
}
