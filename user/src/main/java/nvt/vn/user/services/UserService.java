package nvt.vn.user.services;

import nvt.vn.user.dto.AddressDTO;
import nvt.vn.user.dto.UserRequest;
import nvt.vn.user.dto.UserResponse;
import nvt.vn.user.model.Address;
import nvt.vn.user.model.User;
import nvt.vn.user.repository.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ModelMapper modelMapper;

    public List<UserResponse> fetchAllUsers(){
        return userRepository.findAll().stream().map(this::mapToUserResponse).collect(Collectors.toList());
    }

    public UserRequest addUser(UserRequest user){

        User newUser = modelMapper.map(user, User.class);
        userRepository.save(newUser);
        return user;
    }

    public UserResponse getUserById(String id) {

        UserResponse userResponse = userRepository.findById(id).map(this::mapToUserResponse).orElse(null);
        return userResponse;
    }

    public boolean updateUser(String id, UserRequest updateUser){
        return userRepository.findById(id).map(user -> {
            updateUserFromRequest(user, updateUser);
            userRepository.save(user);
            return true;
        }).orElse(false);
    }

    public void deleteUser(String id) {
        userRepository.deleteById(id);
    }

    private UserResponse mapToUserResponse(User user){
        UserResponse userResponse = new UserResponse();
        userResponse.setId(user.getId().toString());
        userResponse.setFirstName(user.getFirstName());
        userResponse.setLastName(user.getLastName());
        userResponse.setEmail(user.getEmail());
        userResponse.setPhone(user.getPhone());
        userResponse.setRole(user.getRole());

        if (user.getAddress() != null) {
            AddressDTO addressDTO = new AddressDTO();
            addressDTO.setId(user.getAddress().getId());
            addressDTO.setStreet(user.getAddress().getStreet());
            addressDTO.setCity(user.getAddress().getCity());
            addressDTO.setState(user.getAddress().getState());
            addressDTO.setZipCode(user.getAddress().getZipCode());
            addressDTO.setCountry(user.getAddress().getCountry());
            userResponse.setAddress(addressDTO);
        }

        return userResponse;
    }

    private void updateUserFromRequest(User user, UserRequest userRequest) {
        user.setFirstName(userRequest.getFirstName());
        user.setLastName(userRequest.getLastName());
        user.setEmail(userRequest.getEmail());
        user.setPhone(userRequest.getPhone());
        user.setRole(userRequest.getRole());

        if (userRequest.getAddress() != null) {
            if (user.getAddress() == null) {
                user.setAddress(new Address());
            }
            user.getAddress().setStreet(userRequest.getAddress().getStreet());
            user.getAddress().setCity(userRequest.getAddress().getCity());
            user.getAddress().setState(userRequest.getAddress().getState());
            user.getAddress().setZipCode(userRequest.getAddress().getZipCode());
            user.getAddress().setCountry(userRequest.getAddress().getCountry());
        } else {
            user.setAddress(null);
        }
    }
}
