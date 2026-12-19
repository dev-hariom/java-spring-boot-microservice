package com.devhari.identityservice.service;

import com.devhari.identityservice.entity.UserCredential;
import com.devhari.identityservice.repository.UserCredentialRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CustomUserDetailService implements UserDetailsService {

    @Autowired
    private UserCredentialRepository userCredentialRepository;

    @Override
    public UserDetails loadUserByUsername(@NonNull String username) throws UsernameNotFoundException {
        Optional<UserCredential> byName = userCredentialRepository.findByName(username);

        if(byName.isPresent()){
            UserCredential userCredential = byName.get();
            List<GrantedAuthority> authorities = new ArrayList<GrantedAuthority>();
            authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
            return new User(userCredential.getName(), userCredential.getPassword(), authorities);
        }else{
            throw new UsernameNotFoundException("user not found with name : "+username);
        }
    }
}
