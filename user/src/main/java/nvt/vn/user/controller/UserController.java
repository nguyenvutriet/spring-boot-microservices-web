package nvt.vn.user.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nvt.vn.user.dto.UserRequest;
import nvt.vn.user.dto.UserResponse;
import nvt.vn.user.services.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {


    private final UserService userService;
//    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @GetMapping
//    @RequestMapping(value = "/users", method = RequestMethod.GET)
    public ResponseEntity<List<UserResponse>> getAllUsers(){
        return new ResponseEntity<>(userService.fetchAllUsers(), HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<UserRequest> createUser(@RequestBody UserRequest user){
       return new ResponseEntity<>(userService.addUser(user), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUser(@PathVariable String id){
        log.info("Reequest receiived for user: {}", id);

        log.trace("This is TRACE level - ver detailed logs");
        log.debug("This is DEBUG level - useful for debugging");
        log.info("This is INFO level - general information");
        log.warn("This is WARN level - something unexpected happened, but the application is still running");
        log.error("This is ERROR level - an error occurred, application might not be able to continue running");
        UserResponse us = userService.getUserById(id);

        if(us == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        return new ResponseEntity<>(userService.getUserById(id), HttpStatus.FOUND);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Boolean> updateUser(@PathVariable String id, @RequestBody UserRequest user){
        boolean updated = userService.updateUser(id, user);
        if(updated){
            return new ResponseEntity<>(true, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(false, HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable String id){
        userService.deleteUser(id);
        return new ResponseEntity<>("Delete user with id: " + id, HttpStatus.OK);
    }

}
