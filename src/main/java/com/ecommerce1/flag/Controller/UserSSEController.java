/*
 * package com.ecommerce1.flag.Controller;
 * 
 * import com.ecommerce1.flag.Model.User;
 * import com.ecommerce1.flag.Service.UserService;
 * import com.fasterxml.jackson.databind.ObjectMapper;
 * import org.springframework.http.MediaType;
 * import org.springframework.web.bind.annotation.CrossOrigin;
 * import org.springframework.web.bind.annotation.GetMapping;
 * import org.springframework.web.bind.annotation.RestController;
 * import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
 * 
 * import java.util.List;
 * 
 * @CrossOrigin(origins = "*")
 * 
 * @RestController
 * public class UserSSEController {
 * 
 * private final UserService userService;
 * 
 * public UserSSEController(UserService userService) {
 * this.userService = userService;
 * }
 * 
 * @GetMapping(value = "/admin/users-stream", produces =
 * MediaType.TEXT_EVENT_STREAM_VALUE)
 * public SseEmitter streamUsers() {
 * SseEmitter emitter = new SseEmitter();
 * 
 * new Thread(() -> {
 * try {
 * List<User> users = userService.getAllUsers();
 * ObjectMapper mapper = new ObjectMapper(); // JSON mapper
 * 
 * for (User user : users) {
 * String userJson = mapper.writeValueAsString(user);
 * emitter.send(SseEmitter.event()
 * .name("message")
 * .data(userJson)
 * .id(String.valueOf(user.getId())));
 * }
 * emitter.complete();
 * } catch (Exception e) {
 * emitter.completeWithError(e);
 * }
 * }).start();
 * 
 * return emitter;
 * }
 * }
 */