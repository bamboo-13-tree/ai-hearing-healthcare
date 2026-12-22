package kim.boot.hearinghealthcare.service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import kim.boot.hearinghealthcare.dto.HearingAidSettingCreateRequest;
import kim.boot.hearinghealthcare.dto.HearingAidSettingPatchRequest;
import kim.boot.hearinghealthcare.dto.HearingAidSettingResponse;
import kim.boot.hearinghealthcare.entity.HearingAid;
import kim.boot.hearinghealthcare.entity.HearingAidSetting;
import kim.boot.hearinghealthcare.entity.Member;
import kim.boot.hearinghealthcare.repository.HearingAidRepository;
import kim.boot.hearinghealthcare.repository.HearingAidSettingRepository;
import kim.boot.hearinghealthcare.repository.HearingAidUsageLogRepository;
import kim.boot.hearinghealthcare.repository.MemberRepository;
import kim.boot.hearinghealthcare.repository.RecommendationRepository;
import kim.boot.hearinghealthcare.repository.UserFeedbackRepository;

@Service
public class HearingAidSettingService {
    private static final ZoneId ZONE = ZoneId.of("Asia/Seoul");
    private final MemberRepository members;
    private final HearingAidRepository hearingAids;
    private final HearingAidSettingRepository settings;
    private final HearingAidUsageLogRepository usageLogs;
    private final UserFeedbackRepository feedbacks;
    private final RecommendationRepository recommendations;

    public HearingAidSettingService(MemberRepository members, HearingAidRepository hearingAids,
            HearingAidSettingRepository settings, HearingAidUsageLogRepository usageLogs,
            UserFeedbackRepository feedbacks, RecommendationRepository recommendations) {
        this.members = members;
        this.hearingAids = hearingAids;
        this.settings = settings;
        this.usageLogs = usageLogs;
        this.feedbacks = feedbacks;
        this.recommendations = recommendations;
    }

    @Transactional(readOnly = true)
    public List<HearingAidSettingResponse> list(Long memberId, Long hearingAidId) {
        requireUser(memberId, false);
        requireOwnedAid(memberId, hearingAidId, false);
        List<HearingAidSettingResponse> result = new ArrayList<>();
        for (HearingAidSetting item : settings
                .findByHearingAidIdOrderBySettingAtDescSettingIdDesc(hearingAidId)) {
            result.add(response(item));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public HearingAidSettingResponse get(Long memberId, Long hearingAidId, Long settingId) {
        requireUser(memberId, false);
        requireOwnedAid(memberId, hearingAidId, false);
        return response(requireOwnedSetting(hearingAidId, settingId, false));
    }

    @Transactional(readOnly = true)
    public HearingAidSettingResponse current(Long memberId, Long hearingAidId) {
        List<HearingAidSettingResponse> list = list(memberId, hearingAidId);
        if (list.isEmpty()) throw notFound();
        return list.get(0);
    }

    @Transactional
    public HearingAidSettingResponse create(Long memberId, Long hearingAidId,
            HearingAidSettingCreateRequest request) {
        requireUser(memberId, true);
        requireOwnedAid(memberId, hearingAidId, true);
        if (request == null) throw invalid();
        validateAt(request.getSettingAt());
        HearingAidSetting value = new HearingAidSetting();
        value.setHearingAidId(hearingAidId);
        value.setVolumeLevel(request.getVolumeLevel());
        value.setNoiseReductionLevel(request.getNoiseReductionLevel());
        value.setProgramName(normalize(request.getProgramName()));
        value.setMemo(normalize(request.getMemo()));
        value.setSettingAt(request.getSettingAt());
        value.setCreatedAt(now());
        return response(settings.save(value));
    }

    @Transactional
    public HearingAidSettingResponse patch(Long memberId, Long hearingAidId, Long settingId,
            HearingAidSettingPatchRequest request) {
        requireUser(memberId, true);
        requireOwnedAid(memberId, hearingAidId, true);
        HearingAidSetting value = requireOwnedSetting(hearingAidId, settingId, true);
        if (request == null) throw invalid();
        var volume = request.hasVolumeLevel() ? request.getVolumeLevel() : value.getVolumeLevel();
        var noise = request.hasNoiseReductionLevel()
                ? request.getNoiseReductionLevel() : value.getNoiseReductionLevel();
        String program = request.hasProgramName()
                ? normalize(request.getProgramName()) : value.getProgramName();
        String memo = request.hasMemo() ? normalize(request.getMemo()) : value.getMemo();
        LocalDateTime at = request.hasSettingAt() ? request.getSettingAt() : value.getSettingAt();
        validateAt(at);
        if (sameDecimal(volume, value.getVolumeLevel()) && sameDecimal(noise, value.getNoiseReductionLevel())
                && Objects.equals(program, value.getProgramName()) && Objects.equals(memo, value.getMemo())
                && Objects.equals(at, value.getSettingAt())) return response(value);
        rejectReferences(settingId);
        value.setVolumeLevel(volume);
        value.setNoiseReductionLevel(noise);
        value.setProgramName(program);
        value.setMemo(memo);
        value.setSettingAt(at);
        return response(settings.save(value));
    }

    @Transactional
    public void delete(Long memberId, Long hearingAidId, Long settingId) {
        requireUser(memberId, true);
        requireOwnedAid(memberId, hearingAidId, true);
        HearingAidSetting value = requireOwnedSetting(hearingAidId, settingId, true);
        rejectReferences(settingId);
        settings.delete(value);
    }

    private void rejectReferences(Long id) {
        if (usageLogs.existsBySettingId(id) || feedbacks.existsBySettingId(id)
                || recommendations.existsBySettingId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "RESOURCE_IN_USE");
        }
    }
    private void requireUser(Long id, boolean lock) {
        if (id == null || id <= 0) throw unauthenticated();
        Member member = (lock ? members.findLockedByMemberId(id) : members.findById(id))
                .orElseThrow(HearingAidSettingService::unauthenticated);
        if (!"USER".equals(member.getRole())) throw forbidden();
    }
    private HearingAid requireOwnedAid(Long memberId, Long aidId, boolean lock) {
        if (aidId == null || aidId <= 0) throw notFound();
        HearingAid aid = (lock ? hearingAids.findLockedByHearingAidId(aidId)
                : hearingAids.findById(aidId)).orElseThrow(HearingAidSettingService::notFound);
        if (!memberId.equals(aid.getMemberId())) throw notFound();
        return aid;
    }
    private HearingAidSetting requireOwnedSetting(Long aidId, Long id, boolean lock) {
        if (id == null || id <= 0) throw notFound();
        HearingAidSetting value = (lock ? settings.findLockedBySettingId(id) : settings.findById(id))
                .orElseThrow(HearingAidSettingService::notFound);
        if (!aidId.equals(value.getHearingAidId())) throw notFound();
        return value;
    }
    private boolean sameDecimal(java.math.BigDecimal first, java.math.BigDecimal second) {
        return first == null ? second == null : second != null && first.compareTo(second) == 0;
    }
    private void validateAt(LocalDateTime at) {
        if (at == null || at.isAfter(now())) throw invalid();
    }
    private String normalize(String value) {
        if (value == null) return null;
        String result = value.trim();
        if (result.isEmpty()) throw invalid();
        return result;
    }
    private LocalDateTime now() { return LocalDateTime.now(ZONE).truncatedTo(ChronoUnit.MICROS); }
    private HearingAidSettingResponse response(HearingAidSetting value) {
        return new HearingAidSettingResponse(value.getSettingId().toString(),
                value.getHearingAidId().toString(), value.getVolumeLevel(),
                value.getNoiseReductionLevel(), value.getProgramName(), value.getMemo(),
                value.getSettingAt(), value.getCreatedAt());
    }
    private static ResponseStatusException invalid() { return new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_VALUE"); }
    private static ResponseStatusException unauthenticated() { return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED"); }
    private static ResponseStatusException forbidden() { return new ResponseStatusException(HttpStatus.FORBIDDEN, "FORBIDDEN"); }
    private static ResponseStatusException notFound() { return new ResponseStatusException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND"); }
}
