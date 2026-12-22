package kim.boot.hearinghealthcare.controller;

import java.util.List;import org.springframework.http.*;import org.springframework.web.bind.annotation.*;import kim.boot.hearinghealthcare.common.JsonInputValidator;import kim.boot.hearinghealthcare.dto.*;import kim.boot.hearinghealthcare.service.HearingAidStatusLogService;import tools.jackson.databind.JsonNode;
@RestController @RequestMapping(path="/api/hearing-aids/{aid_id}/status-logs",produces=MediaType.APPLICATION_JSON_VALUE)
public class HearingAidStatusLogController {
 private final HearingAidStatusLogService service;public HearingAidStatusLogController(HearingAidStatusLogService service){this.service=service;}
 @GetMapping public List<HearingAidStatusLogResponse> list(@RequestAttribute(name="verifiedMemberId",required=false)Long m,@PathVariable("aid_id")String a){return service.list(m,id(a));}
 @GetMapping("/{status_log_id}") public HearingAidStatusLogResponse get(@RequestAttribute(name="verifiedMemberId",required=false)Long m,@PathVariable("aid_id")String a,@PathVariable("status_log_id")String i){return service.get(m,id(a),id(i));}
 @PostMapping(consumes=MediaType.APPLICATION_JSON_VALUE) public ResponseEntity<HearingAidStatusLogResponse> create(@RequestAttribute(name="verifiedMemberId",required=false)Long m,@PathVariable("aid_id")String a,@RequestBody JsonNode n){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(m,id(a),HearingAidStatusLogCreateRequest.fromJson(n)));}
 @PatchMapping(path="/{status_log_id}",consumes=MediaType.APPLICATION_JSON_VALUE) public HearingAidStatusLogResponse patch(@RequestAttribute(name="verifiedMemberId",required=false)Long m,@PathVariable("aid_id")String a,@PathVariable("status_log_id")String i,@RequestBody JsonNode n){return service.patch(m,id(a),id(i),HearingAidStatusLogPatchRequest.fromJson(n));}
 @DeleteMapping("/{status_log_id}") public ResponseEntity<Void> delete(@RequestAttribute(name="verifiedMemberId",required=false)Long m,@PathVariable("aid_id")String a,@PathVariable("status_log_id")String i){service.delete(m,id(a),id(i));return ResponseEntity.noContent().build();}
 @PatchMapping(path="/{status_log_id}/verification",consumes=MediaType.APPLICATION_JSON_VALUE) public HearingAidStatusLogResponse verify(@RequestAttribute(name="verifiedMemberId",required=false)Long m,@PathVariable("aid_id")String a,@PathVariable("status_log_id")String i,@RequestBody JsonNode n){return service.verify(m,id(a),id(i),HearingAidStatusVerificationRequest.fromJson(n));}
 @PatchMapping(path="/{status_log_id}/correction",consumes=MediaType.APPLICATION_JSON_VALUE) public HearingAidStatusLogResponse correct(@RequestAttribute(name="verifiedMemberId",required=false)Long m,@PathVariable("aid_id")String a,@PathVariable("status_log_id")String i,@RequestBody JsonNode n){return service.correct(m,id(a),id(i),HearingAidStatusLogPatchRequest.fromJson(n));}
 private long id(String value){return JsonInputValidator.externalId(value);}
}
