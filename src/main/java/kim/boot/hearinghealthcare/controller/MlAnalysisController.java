package kim.boot.hearinghealthcare.controller;

import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import kim.boot.hearinghealthcare.common.JsonInputValidator;
import kim.boot.hearinghealthcare.dto.MlAnalysisResponse;
import kim.boot.hearinghealthcare.dto.MlAnalysisRequest;
import kim.boot.hearinghealthcare.service.MlAnalysisService;
import org.springframework.http.HttpStatus;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping(path="/api/ml/analyses", produces=MediaType.APPLICATION_JSON_VALUE)
public class MlAnalysisController {
    private final MlAnalysisService service;
    public MlAnalysisController(MlAnalysisService service) { this.service = service; }

    @PostMapping(consumes=MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<MlAnalysisResponse> create(@RequestAttribute(name="verifiedMemberId", required=false) Long memberId,
            @RequestBody JsonNode input) {
        var outcome = service.analyze(memberId, MlAnalysisRequest.fromJson(input));
        return ResponseEntity.status(outcome.created() ? HttpStatus.CREATED : HttpStatus.OK).body(outcome.response());
    }

    @GetMapping
    public List<MlAnalysisResponse> list(@RequestAttribute(name="verifiedMemberId", required=false) Long memberId,
            @RequestParam(name="analysis_type", required=false) String analysisType) {
        return service.list(memberId, analysisType);
    }
    @GetMapping("/{analysis_id}")
    public MlAnalysisResponse get(@RequestAttribute(name="verifiedMemberId", required=false) Long memberId,
            @PathVariable("analysis_id") String id) {
        return service.get(memberId, JsonInputValidator.externalId(id));
    }
    @DeleteMapping("/{analysis_id}")
    public ResponseEntity<Void> delete(@RequestAttribute(name="verifiedMemberId", required=false) Long memberId,
            @PathVariable("analysis_id") String id) {
        service.delete(memberId, JsonInputValidator.externalId(id));
        return ResponseEntity.noContent().build();
    }
}
