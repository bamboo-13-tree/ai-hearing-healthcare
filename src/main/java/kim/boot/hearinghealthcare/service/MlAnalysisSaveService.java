package kim.boot.hearinghealthcare.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import kim.boot.hearinghealthcare.dto.MlAnalysisRequest;
import kim.boot.hearinghealthcare.entity.MlAnalysisResult;
import kim.boot.hearinghealthcare.entity.Recommendation;
import kim.boot.hearinghealthcare.repository.*;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

@Service
public class MlAnalysisSaveService {
    private final MemberRepository members;
    private final HearingAidRepository aids;
    private final ProductRepository products;
    private final MlAnalysisResultRepository analyses;
    private final RecommendationRepository recommendations;
    private final MlAnalysisInputService inputs;
    private final JsonMapper mapper;

    public MlAnalysisSaveService(MemberRepository members, HearingAidRepository aids, ProductRepository products,
                                 MlAnalysisResultRepository analyses, RecommendationRepository recommendations,
                                 MlAnalysisInputService inputs, JsonMapper mapper) {
        this.members = members; this.aids = aids; this.products = products; this.analyses = analyses;
        this.recommendations = recommendations; this.inputs = inputs; this.mapper = mapper;
    }

    @Transactional
    public Saved save(Long memberId, MlAnalysisRequest request, MlAnalysisInputService.Snapshot snapshot,
                                 String key, ObjectNode result) {
        var member = members.findLockedByMemberId(memberId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED"));
        if (!"USER".equals(member.getRole())) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "FORBIDDEN");
        if (snapshot.aidId() != null) {
            var aid = aids.findLockedByHearingAidId(snapshot.aidId()).filter(a -> memberId.equals(a.getMemberId()))
                    .orElseThrow(MlAnalysisSaveService::notFound);
            if (aid.getProductId() != null) products.findLockedByProductId(aid.getProductId()).orElseThrow(MlAnalysisSaveService::notFound);
        }
        var current = inputs.prepare(memberId, request);
        if (!Objects.equals(key, current.key(memberId, mapper)))
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "INSUFFICIENT_DATA");
        var existing = analyses.findByAnalysisKey(key);
        if (existing.isPresent()) {
            if (!memberId.equals(existing.get().getMemberId())) throw notFound();
            return new Saved(existing.get(), false);
        }
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Seoul")).truncatedTo(ChronoUnit.MICROS);
        MlAnalysisResult analysis = new MlAnalysisResult();
        analysis.setMemberId(memberId); analysis.setHearingAidId(snapshot.aidId());
        analysis.setAnalysisType(snapshot.type()); analysis.setLearningType(MlAnalysisRequest.learningType(snapshot.type()));
        analysis.setAnalysisKey(key); analysis.setModelVersion(snapshot.modelVersion());
        analysis.setPeriodStart(snapshot.start()); analysis.setPeriodEnd(snapshot.end());
        analysis.setInputData(mapper.writeValueAsString(snapshot.inputData()));
        analysis.setResultData(mapper.writeValueAsString(result)); analysis.setDataSource(snapshot.dataSource());
        analysis.setAnalyzedAt(now); analysis.setCreatedAt(now);
        analysis = analyses.saveAndFlush(analysis);
        if (MlAnalysisRequest.SETTING.equals(snapshot.type())) {
            Recommendation recommendation = new Recommendation();
            recommendation.setAnalysisId(analysis.getAnalysisId()); recommendation.setHearingAidId(snapshot.aidId());
            recommendation.setSettingId(snapshot.settingId());
            BigDecimal volume = result.get("volume_level").decimalValue(), noise = result.get("noise_reduction_level").decimalValue();
            String program = result.get("program_name").stringValue();
            ObjectNode recKey = mapper.createObjectNode().put("analysis_key", key)
                    .put("hearing_aid_id", snapshot.aidId().toString())
                    .put("setting_id", snapshot.settingId() == null ? null : snapshot.settingId().toString())
                    .put("volume_level", volume).put("noise_reduction_level", noise).put("program_name", program);
            recommendation.setRecommendationKey(MlAnalysisInputService.hash(mapper.writeValueAsString(recKey)));
            recommendation.setVolumeLevel(volume); recommendation.setNoiseReductionLevel(noise);
            recommendation.setProgramName(program); recommendation.setReason("교육용 모델 프로파일 추천 결과입니다. 실제 기기에 자동 적용되지 않습니다.");
            recommendation.setCreatedAt(now);
            recommendations.saveAndFlush(recommendation);
        }
        return new Saved(analysis, true);
    }

    public record Saved(MlAnalysisResult row, boolean created) {}

    @Transactional(readOnly = true)
    public Optional<MlAnalysisResult> findCommitted(String key) {
        return analyses.findByAnalysisKey(key);
    }

    private static ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND");
    }
}
