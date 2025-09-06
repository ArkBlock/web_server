package net.bit41.apiserver.security.user;

import lombok.RequiredArgsConstructor;
import net.bit41.apiserver.exception.ApiUserEmailNotFoundException;
import net.bit41.apiserver.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ApiUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var user = userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("The user with the email is not found.",
                        new ApiUserEmailNotFoundException(username)));

        return new ApiUserDetails(user);
    }
}
