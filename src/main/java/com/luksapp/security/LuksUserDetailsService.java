package com.luksapp.security;

import com.luksapp.model.Administrador;
import com.luksapp.model.Cliente;
import com.luksapp.repository.AdministradorRepository;
import com.luksapp.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LuksUserDetailsService implements UserDetailsService {

    private final ClienteRepository clienteRepository;
    private final AdministradorRepository adminRepository;

    @Override
    public UserDetails loadUserByUsername(String identificador) throws UsernameNotFoundException {
        // 1. Buscar en Clientes (Prioridad)
        Optional<Cliente> clienteOpt = clienteRepository.findByTelefono(identificador);
        if (clienteOpt.isPresent()) {
            return new User(
                    clienteOpt.get().getTelefono(),
                    clienteOpt.get().getPasswordHash(),
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_CLIENTE")) // <--- IMPORTANTE
            );
        }

        // 2. Buscar en Admins
        Optional<Administrador> adminOpt = adminRepository.findByEmail(identificador);
        if (adminOpt.isPresent()) {
            return new User(
                    adminOpt.get().getEmail(),
                    adminOpt.get().getPasswordHash(),
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN")) // <--- IMPORTANTE
            );
        }

        throw new UsernameNotFoundException("Usuario no encontrado: " + identificador);
    }
}