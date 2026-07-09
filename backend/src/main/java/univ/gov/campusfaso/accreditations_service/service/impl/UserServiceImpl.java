package univ.gov.campusfaso.accreditations_service.service.impl;

import com.github.dozermapper.core.Mapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import univ.gov.campusfaso.accreditations_service.dao.entity.User;
import univ.gov.campusfaso.accreditations_service.dao.repository.UserRepository;
import univ.gov.campusfaso.accreditations_service.dto.UserDTO;
import univ.gov.campusfaso.accreditations_service.service.UserService;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final Mapper mapper;

    /**
     * @param createUserDTO
     * @return
     */
    @Override
    public UserDTO create(UserDTO createUserDTO) {
        User user = mapper.map(createUserDTO, User.class);
        user = userRepository.save(user);
        return mapper.map(user, UserDTO.class);
    }
}
