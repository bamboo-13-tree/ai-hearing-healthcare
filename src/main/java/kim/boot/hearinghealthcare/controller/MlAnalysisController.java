package kim.boot.hearinghealthcare.controller;

import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import kim.boot.hearinghealthcare.common.JsonInputValidator;
import kim.boot.hearinghealthcare.dto.MlAnalysisResponse;
import kim.boot.hearinghealthcare.service.MlAnalysisService;

@RestController
@RequestMapping(path="/api/ml/analyses", produces=MediaType.APPLICATION_JSON_VALUE)
public class MlAnalysisController {
    private final MlAnalysisService service;
    public MlAnalysisController(MlAnalysisService service) { this.service = service; }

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
