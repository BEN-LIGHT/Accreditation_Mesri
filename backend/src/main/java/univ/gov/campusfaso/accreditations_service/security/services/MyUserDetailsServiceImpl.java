package univ.gov.campusfaso.accreditations_service.security.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import univ.gov.campusfaso.accreditations_service.dao.entity.User;
import univ.gov.campusfaso.accreditations_service.dao.repository.UserRepository;

import java.util.Optional;

/**
 * Implementation de userDetailService permettant de charger un utilisateur
 * à travers son username et de retourner un UserDetails, pour
 * l'authentification et la validation.
 *
 * NOTE : @Service est intentionnellement retiré pour éviter un conflit de
 * beans avec AccreditationsUserDetailsService. Un seul UserDetailsService
 * peut être enregistré dans le contexte Spring. En mode Keycloak/JWT,
 * UserDetailsService n'est pas utilisé (Spring Security OAuth2 Resource
 * Server gère la validation du JWT directement).
 *
 * @author yigalpen
 */

// @Service  ← retiré pour éviter NoUniqueBeanDefinitionException
public class MyUserDetailsServiceImpl implements UserDetailsService {
    @Autowired
    UserRepository userRepository;


    @Override
    public UserDetails loadUserByUsername(String userName) throws UsernameNotFoundException {
        Optional<User> user = userRepository.findByUsername(userName);
        user.orElseThrow(() -> new UsernameNotFoundException("User not found"));
        MyUserDetailsImpl myUserDetails = user.map(MyUserDetailsImpl::new).get();
        return myUserDetails;
    }

}
