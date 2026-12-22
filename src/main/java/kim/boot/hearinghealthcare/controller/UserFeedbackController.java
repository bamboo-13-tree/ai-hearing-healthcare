package kim.boot.hearinghealthcare.controller;
import java.util.List;import org.springframework.http.*;import org.springframework.web.bind.annotation.*;import kim.boot.hearinghealthcare.common.JsonInputValidator;import kim.boot.hearinghealthcare.dto.*;import kim.boot.hearinghealthcare.service.UserFeedbackService;import tools.jackson.databind.JsonNode;
@RestController @RequestMapping(path="/api/feedbacks",produces=MediaType.APPLICATION_JSON_VALUE)
public class UserFeedbackController{
 private final UserFeedbackService service;public UserFeedbackController(UserFeedbackService s){service=s;}
 @GetMapping public List<UserFeedbackResponse> list(@RequestAttribute(name="verifiedMemberId",required=false)Long m){return service.list(m);}
 @GetMapping("/{feedback_id}")public UserFeedbackResponse get(@RequestAttribute(name="verifiedMemberId",required=false)Long m,@PathVariable("feedback_id")String id){return service.get(m,JsonInputValidator.externalId(id));}
 @PostMapping(consumes=MediaType.APPLICATION_JSON_VALUE)public ResponseEntity<UserFeedbackResponse> create(@RequestAttribute(name="verifiedMemberId",required=false)Long m,@RequestBody JsonNode j){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(m,UserFeedbackCreateRequest.fromJson(j)));}
 @PatchMapping(path="/{feedback_id}",consumes=MediaType.APPLICATION_JSON_VALUE)public UserFeedbackResponse patch(@RequestAttribute(name="verifiedMemberId",required=false)Long m,@PathVariable("feedback_id")String id,@RequestBody JsonNode j){return service.patch(m,JsonInputValidator.externalId(id),UserFeedbackPatchRequest.fromJson(j));}
 @DeleteMapping("/{feedback_id}")public ResponseEntity<Void> delete(@RequestAttribute(name="verifiedMemberId",required=false)Long m,@PathVariable("feedback_id")String id){service.delete(m,JsonInputValidator.externalId(id));return ResponseEntity.noContent().build();}
}
