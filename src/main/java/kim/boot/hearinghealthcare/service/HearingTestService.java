package kim.boot.hearinghealthcare.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import kim.boot.hearinghealthcare.dto.*;
import kim.boot.hearinghealthcare.entity.HearingTest;
import kim.boot.hearinghealthcare.entity.HearingTestResult;
import kim.boot.hearinghealthcare.entity.Member;
import kim.boot.hearinghealthcare.repository.HearingTestRepository;
import kim.boot.hearinghealthcare.repository.HearingTestResultRepository;
import kim.boot.hearinghealthcare.repository.MemberRepository;

@Service
public class HearingTestService {
    private static final ZoneId ZONE=ZoneId.of("Asia/Seoul");
    private static final Set<Integer> AIR=Set.of(250,500,1000,2000,3000,4000,6000,8000);
    private static final Set<Integer> BONE=Set.of(250,500,1000,2000,4000);
    private final MemberRepository members; private final HearingTestRepository tests; private final HearingTestResultRepository results;
    public HearingTestService(MemberRepository m,HearingTestRepository t,HearingTestResultRepository r){members=m;tests=t;results=r;}

    @Transactional(readOnly=true) public List<HearingTestResponse> list(Long memberId){user(memberId,false);return tests.findByMemberIdOrderByTestDateDesc(memberId).stream().map(this::response).toList();}
    @Transactional(readOnly=true) public HearingTestResponse get(Long memberId,Long testId){user(memberId,false);return response(owned(memberId,testId,false));}
    @Transactional public HearingTestResponse create(Long memberId,HearingTestCreateRequest q){user(memberId,true);if(q==null)throw invalid();validateTest(q.getTestType(),q.getTestDate());LocalDateTime now=now();HearingTest e=new HearingTest();e.setMemberId(memberId);e.setTestType(norm(q.getTestType()));e.setTestDate(q.getTestDate());e.setTestProvider(text(q.getTestProvider()));e.setResultSummary(text(q.getResultSummary()));e.setDataSource("MANUAL");e.setMemo(text(q.getMemo()));e.setCreatedAt(now);e.setUpdatedAt(now);return response(tests.saveAndFlush(e));}
    @Transactional public HearingTestResponse patch(Long memberId,Long testId,HearingTestPatchRequest q){user(memberId,true);if(q==null)throw invalid();HearingTest e=owned(memberId,testId,true);String type=q.hasTestType()?norm(q.getTestType()):e.getTestType();LocalDate date=q.hasTestDate()?q.getTestDate():e.getTestDate();validateTest(type,date);boolean changed=false;
        if(q.hasTestType()&&!Objects.equals(e.getTestType(),type)){e.setTestType(type);changed=true;}if(q.hasTestDate()&&!Objects.equals(e.getTestDate(),date)){e.setTestDate(date);changed=true;}if(q.hasTestProvider()){String v=text(q.getTestProvider());if(!Objects.equals(e.getTestProvider(),v)){e.setTestProvider(v);changed=true;}}if(q.hasResultSummary()){String v=text(q.getResultSummary());if(!Objects.equals(e.getResultSummary(),v)){e.setResultSummary(v);changed=true;}}if(q.hasMemo()){String v=text(q.getMemo());if(!Objects.equals(e.getMemo(),v)){e.setMemo(v);changed=true;}}if(changed){e.setUpdatedAt(now());tests.flush();}return response(e);}
    @Transactional public void delete(Long memberId,Long testId){user(memberId,true);HearingTest e=owned(memberId,testId,true);List<HearingTestResult> children=results.findByHearingTestId(e.getHearingTestId());if(!children.isEmpty()){results.deleteAll(children);results.flush();}tests.delete(e);tests.flush();}

    @Transactional(readOnly=true) public List<HearingTestResultResponse> listResults(Long memberId,Long testId){user(memberId,false);HearingTest p=owned(memberId,testId,false);return results.findByHearingTestId(p.getHearingTestId()).stream().map(this::response).toList();}
    @Transactional(readOnly=true) public HearingTestResultResponse getResult(Long memberId,Long testId,Long resultId){user(memberId,false);owned(memberId,testId,false);return response(ownedResult(testId,resultId,false));}
    @Transactional public HearingTestResultResponse createResult(Long memberId,Long testId,HearingTestResultCreateRequest q){user(memberId,true);HearingTest p=owned(memberId,testId,true);if(q==null)throw invalid();String status=q.getResultStatus()==null?"MEASURED":norm(q.getResultStatus());String ear=norm(q.getEarSide()),method=norm(q.getMeasurementMethod());validateResult(ear,q.getFrequencyHz(),q.getHearingThreshold(),method,status,q.getOutputLimitDb());if(results.existsByHearingTestIdAndEarSideAndFrequencyHzAndMeasurementMethod(p.getHearingTestId(),ear,q.getFrequencyHz(),method))throw duplicate();HearingTestResult e=new HearingTestResult();e.setHearingTestId(p.getHearingTestId());e.setEarSide(ear);e.setFrequencyHz(q.getFrequencyHz());e.setHearingThreshold(q.getHearingThreshold());e.setMeasurementMethod(method);e.setResultStatus(status);e.setOutputLimitDb(q.getOutputLimitDb());e.setCreatedAt(now());return response(results.saveAndFlush(e));}
    @Transactional public HearingTestResultResponse patchResult(Long memberId,Long testId,Long resultId,HearingTestResultPatchRequest q){user(memberId,true);owned(memberId,testId,true);if(q==null)throw invalid();HearingTestResult e=ownedResult(testId,resultId,true);String ear=q.hasEarSide()?norm(q.getEarSide()):e.getEarSide(),method=q.hasMeasurementMethod()?norm(q.getMeasurementMethod()):e.getMeasurementMethod(),status=q.hasResultStatus()?norm(q.getResultStatus()):e.getResultStatus();Integer freq=q.hasFrequencyHz()?q.getFrequencyHz():e.getFrequencyHz();BigDecimal threshold=q.hasHearingThreshold()?q.getHearingThreshold():e.getHearingThreshold(),limit=q.hasOutputLimitDb()?q.getOutputLimitDb():e.getOutputLimitDb();validateResult(ear,freq,threshold,method,status,limit);if(results.existsByHearingTestIdAndEarSideAndFrequencyHzAndMeasurementMethodAndHearingTestResultIdNot(testId,ear,freq,method,resultId))throw duplicate();boolean changed=false;if(!Objects.equals(e.getEarSide(),ear)){e.setEarSide(ear);changed=true;}if(!Objects.equals(e.getFrequencyHz(),freq)){e.setFrequencyHz(freq);changed=true;}if(!sameDecimal(e.getHearingThreshold(),threshold)){e.setHearingThreshold(threshold);changed=true;}if(!Objects.equals(e.getMeasurementMethod(),method)){e.setMeasurementMethod(method);changed=true;}if(!Objects.equals(e.getResultStatus(),status)){e.setResultStatus(status);changed=true;}if(!sameDecimal(e.getOutputLimitDb(),limit)){e.setOutputLimitDb(limit);changed=true;}if(changed)results.flush();return response(e);}
    @Transactional public void deleteResult(Long memberId,Long testId,Long resultId){user(memberId,true);owned(memberId,testId,true);HearingTestResult e=ownedResult(testId,resultId,true);results.delete(e);results.flush();}

    private Member user(Long id,boolean lock){if(id==null||id<=0)throw unauth();Member m=(lock?members.findLockedByMemberId(id):members.findById(id)).orElseThrow(HearingTestService::unauth);if(!"USER".equals(m.getRole()))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"FORBIDDEN");return m;}
    private HearingTest owned(Long memberId,Long id,boolean lock){if(id==null||id<=0)throw notFound();HearingTest e=(lock?tests.findLockedByHearingTestId(id):tests.findById(id)).orElseThrow(HearingTestService::notFound);if(!memberId.equals(e.getMemberId()))throw notFound();return e;}
    private HearingTestResult ownedResult(Long testId,Long id,boolean lock){if(id==null||id<=0)throw notFound();HearingTestResult e=(lock?results.findLockedByHearingTestResultId(id):results.findById(id)).orElseThrow(HearingTestService::notFound);if(!testId.equals(e.getHearingTestId()))throw notFound();return e;}
    private void validateTest(String type,LocalDate date){String t=norm(type);if(t==null||!Set.of("ONLINE","PROFESSIONAL").contains(t)||date==null||date.isAfter(LocalDate.now(ZONE)))throw invalid();}
    private void validateResult(String ear,Integer frequency,BigDecimal threshold,String method,String status,BigDecimal limit){if(ear==null||frequency==null||status==null||!Set.of("LEFT","RIGHT").contains(ear)||!("AIR".equals(method)?AIR:"BONE".equals(method)?BONE:Set.<Integer>of()).contains(frequency)||!Set.of("MEASURED","NO_RESPONSE").contains(status))throw invalid();if("MEASURED".equals(status)&&threshold==null||"NO_RESPONSE".equals(status)&&threshold!=null||threshold!=null&&limit!=null&&threshold.compareTo(limit)>0)throw invalid();}
    private boolean sameDecimal(BigDecimal first, BigDecimal second) {
        return first == null ? second == null : second != null && first.compareTo(second) == 0;
    }
    private String norm(String v){return v;}private String text(String v){if(v==null)return null;String t=v.trim();if(t.isEmpty())throw invalid();return t;}private LocalDateTime now(){return LocalDateTime.now(ZONE).truncatedTo(ChronoUnit.MICROS);}
    private HearingTestResponse response(HearingTest e){return new HearingTestResponse(String.valueOf(e.getHearingTestId()),String.valueOf(e.getMemberId()),e.getTestType(),e.getTestDate(),e.getTestProvider(),e.getResultSummary(),e.getDataSource(),e.getMemo(),e.getCreatedAt(),e.getUpdatedAt());}
    private HearingTestResultResponse response(HearingTestResult e){return new HearingTestResultResponse(String.valueOf(e.getHearingTestResultId()),String.valueOf(e.getHearingTestId()),e.getEarSide(),e.getFrequencyHz(),e.getHearingThreshold(),e.getMeasurementMethod(),e.getResultStatus(),e.getOutputLimitDb(),e.getCreatedAt());}
    private static ResponseStatusException invalid(){return new ResponseStatusException(HttpStatus.BAD_REQUEST,"INVALID_VALUE");}private static ResponseStatusException duplicate(){return invalid();}private static ResponseStatusException notFound(){return new ResponseStatusException(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND");}private static ResponseStatusException unauth(){return new ResponseStatusException(HttpStatus.UNAUTHORIZED,"UNAUTHENTICATED");}
}
