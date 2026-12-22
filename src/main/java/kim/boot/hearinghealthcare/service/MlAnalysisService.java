package kim.boot.hearinghealthcare.service;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import kim.boot.hearinghealthcare.dto.MlAnalysisResponse;
import kim.boot.hearinghealthcare.entity.HearingAid;
import kim.boot.hearinghealthcare.entity.Member;
import kim.boot.hearinghealthcare.entity.MlAnalysisResult;
import kim.boot.hearinghealthcare.entity.Recommendation;
import kim.boot.hearinghealthcare.repository.*;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Service
public class MlAnalysisService {
    private static final Set<String> ANALYSIS_TYPES = Set.of("NOISE_ENVIRONMENT_CLASSIFICATION",
            "HEARING_CHANGE_PREDICTION", "HEARING_AID_SETTING_RECOMMENDATION", "HEARING_AID_ANOMALY_DETECTION",
            "HEARING_CHANGE_PATTERN", "USER_ENVIRONMENT_ANALYSIS", "ABNORMAL_USAGE_PATTERN");
    private final MemberRepository members;
    private final HearingAidRepository aids;
    private final HearingAidSettingRepository settings;
    private final MlAnalysisResultRepository analyses;
    private final RecommendationRepository recommendations;
    private final JsonMapper mapper;

    public MlAnalysisService(MemberRepository members, HearingAidRepository aids, HearingAidSettingRepository settings,
            MlAnalysisResultRepository analyses, RecommendationRepository recommendations, JsonMapper mapper) {
        this.members = members;
        this.aids = aids;
        this.settings = settings;
        this.analyses = analyses;
        this.recommendations = recommendations;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<MlAnalysisResponse> list(Long memberId, String analysisType) {
        requireUser(memberId, false);
        if (analysisType != null && !ANALYSIS_TYPES.contains(analysisType)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_VALUE");
        }
        return analyses.findByMemberId(memberId).stream()
                .filter(row -> analysisType == null || analysisType.equals(row.getAnalysisType()))
                .filter(row -> aidOwned(memberId, row.getHearingAidId()))
                .map(this::response).toList();
    }

    @Transactional(readOnly = true)
    public MlAnalysisResponse get(Long memberId, Long id) {
        requireUser(memberId, false);
        MlAnalysisResult row = owned(memberId, id, false);
        if (!aidOwned(memberId, row.getHearingAidId())) throw notFound();
        return response(row);
    }

    @Transactional
    public void delete(Long memberId, Long id) {
        requireUser(memberId, true);
        MlAnalysisResult snapshot = owned(memberId, id, false);
        Long aidId = snapshot.getHearingAidId();
        if (aidId != null) {
            HearingAid aid = aids.findLockedByHearingAidId(aidId).orElseThrow(MlAnalysisService::notFound);
            if (!memberId.equals(aid.getMemberId())) throw notFound();
        }
        MlAnalysisResult analysis = owned(memberId, id, true);
        if (!Objects.equals(aidId, analysis.getHearingAidId())) throw notFound();
        recommendations.findByAnalysisId(id).ifPresent(recommendation -> {
            if (!validRecommendationReference(analysis, recommendation)) throw notFound();
            recommendations.delete(recommendation);
            recommendations.flush();
        });
        analyses.delete(analysis);
        analyses.flush();
    }

    private boolean validRecommendationReference(MlAnalysisResult analysis, Recommendation rec) {
        if (!Objects.equals(analysis.getAnalysisId(), rec.getAnalysisId()) || analysis.getHearingAidId() == null
                || !Objects.equals(analysis.getHearingAidId(), rec.getHearingAidId())) return false;
        return rec.getSettingId() == null || settings.findById(rec.getSettingId())
                .filter(setting -> Objects.equals(setting.getHearingAidId(), rec.getHearingAidId())).isPresent();
    }

    private boolean aidOwned(Long memberId, Long aidId) {
        return aidId == null || aids.findById(aidId).filter(aid -> memberId.equals(aid.getMemberId())).isPresent();
    }

    private MlAnalysisResult owned(Long memberId, Long id, boolean lock) {
        if (id == null || id <= 0) throw notFound();
        return (lock ? analyses.findLockedByAnalysisId(id) : analyses.findById(id))
                .filter(row -> memberId.equals(row.getMemberId())).orElseThrow(MlAnalysisService::notFound);
    }

    private void requireUser(Long id, boolean lock) {
        if (id == null || id <= 0) throw unauthenticated();
        Member member = (lock ? members.findLockedByMemberId(id) : members.findById(id))
                .orElseThrow(MlAnalysisService::unauthenticated);
        if (!"USER".equals(member.getRole())) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "FORBIDDEN");
    }

    private MlAnalysisResponse response(MlAnalysisResult row) {
        return new MlAnalysisResponse(row.getAnalysisId().toString(),
                row.getHearingAidId() == null ? null : row.getHearingAidId().toString(), row.getAnalysisType(),
                row.getLearningType(), row.getModelVersion(), row.getPeriodStart(), row.getPeriodEnd(),
                jsonObject(row.getInputData()), jsonObject(row.getResultData()), row.getDataSource(),
                row.getAnalyzedAt(), row.getCreatedAt());
    }

    private JsonNode jsonObject(String source) {
        JsonNode node;
        try {
            node = mapper.readTree(source);
        } catch (RuntimeException exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_SERVER_ERROR");
        }
        if (node == null || !node.isObject()) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_SERVER_ERROR");
        }
        return node;
    }

    private static ResponseStatusException notFound() { return new ResponseStatusException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND"); }
    private static ResponseStatusException unauthenticated() { return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED"); }
}
