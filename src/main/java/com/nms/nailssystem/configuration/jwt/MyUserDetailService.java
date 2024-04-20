package com.nms.nailssystem.configuration.jwt;

import com.nms.nailssystem.configuration.exception.ResourceNotFoundException;
import com.nms.nailssystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class MyUserDetailService implements UserDetailsService {

    @Autowired
    UserRepository userRepository;

    @Override
    @Cacheable(value = "userByUsername", key = "#userName")
    public UserDetails loadUserByUsername(String userName) throws UsernameNotFoundException {

        Optional<com.nms.nailssystem.domain.User> user = userRepository.findByUsername(userName);

        if (user.isEmpty()) {
            throw new ResourceNotFoundException("Not Found", "Incorrect username or password", null, null);
        } else {
            return user.get();
        }
    }

    @CacheEvict(value = "userByUsername", key = "#cacheKey")
    public void evictSingleCacheValue(String cacheKey) {
    }
}
