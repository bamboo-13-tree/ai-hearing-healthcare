package kim.boot.hearinghealthcare.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import kim.boot.hearinghealthcare.dto.RecommendationResponse;
import kim.boot.hearinghealthcare.entity.HearingAid;
import kim.boot.hearinghealthcare.entity.Member;
import kim.boot.hearinghealthcare.entity.Recommendation;
import kim.boot.hearinghealthcare.repository.*;

@Service
public class RecommendationService {
    private final MemberRepository members;
    private final HearingAidRepository aids;
    private final HearingAidSettingRepository settings;
    private final MlAnalysisResultRepository analyses;
    private final RecommendationRepository recommendations;

    public RecommendationService(MemberRepository members, HearingAidRepository aids, HearingAidSettingRepository settings,
            MlAnalysisResultRepository analyses, RecommendationRepository recommendations) {
        this.members = members;
        this.aids = aids;
        this.settings = settings;
        this.analyses = analyses;
        this.recommendations = recommendations;
    }

    @Transactional(readOnly = true)
    public List<RecommendationResponse> list(Long memberId, Long aidId) {
        requireUser(memberId);
        List<HearingAid> devices = aidId == null ? aids.findByMemberId(memberId) : List.of(ownedAid(memberId, aidId));
        List<RecommendationResponse> output = new ArrayList<>();
        for (HearingAid device : devices) {
            for (Recommendation row : recommendations.findByHearingAidId(device.getHearingAidId())) {
                if (consistent(memberId, row)) output.add(response(row));
            }
        }
        return output;
    }

    @Transactional(readOnly = true)
    public RecommendationResponse get(Long memberId, Long id) {
        requireUser(memberId);
        if (id == null || id <= 0) throw notFound();
        Recommendation row = recommendations.findById(id).orElseThrow(RecommendationService::notFound);
        ownedAid(memberId, row.getHearingAidId());
        if (!consistent(memberId, row)) throw notFound();
        return response(row);
    }

    private boolean consistent(Long memberId, Recommendation row) {
        boolean validAnalysis = analyses.findById(row.getAnalysisId()).filter(analysis ->
                memberId.equals(analysis.getMemberId()) && Objects.equals(row.getHearingAidId(), analysis.getHearingAidId())
                && "HEARING_AID_SETTING_RECOMMENDATION".equals(analysis.getAnalysisType())).isPresent();
        return validAnalysis && (row.getSettingId() == null || settings.findById(row.getSettingId())
                .filter(setting -> Objects.equals(row.getHearingAidId(), setting.getHearingAidId())).isPresent());
    }

    private HearingAid ownedAid(Long memberId, Long id) {
        if (id == null || id <= 0) throw notFound();
        return aids.findById(id).filter(aid -> memberId.equals(aid.getMemberId())).orElseThrow(RecommendationService::notFound);
    }

    private void requireUser(Long id) {
        if (id == null || id <= 0) throw unauthenticated();
        Member member = members.findById(id).orElseThrow(RecommendationService::unauthenticated);
        if (!"USER".equals(member.getRole())) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "FORBIDDEN");
    }

    private RecommendationResponse response(Recommendation row) {
        return new RecommendationResponse(row.getRecommendationId().toString(), row.getAnalysisId().toString(),
                row.getHearingAidId().toString(), row.getSettingId() == null ? null : row.getSettingId().toString(),
                row.getVolumeLevel(), row.getNoiseReductionLevel(), row.getProgramName(), row.getReason(), row.getCreatedAt());
    }
    private static ResponseStatusException notFound() { return new ResponseStatusException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND"); }
    private static ResponseStatusException unauthenticated() { return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED"); }
}
