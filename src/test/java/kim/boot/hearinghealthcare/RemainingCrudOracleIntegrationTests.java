package kim.boot.hearinghealthcare;

import static org.mockito.Mockito.mock;

import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;
import javax.sql.DataSource;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;
import kim.boot.hearinghealthcare.dto.*;
import kim.boot.hearinghealthcare.entity.*;
import kim.boot.hearinghealthcare.repository.*;
import kim.boot.hearinghealthcare.service.*;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.NONE,properties={
        "spring.jpa.hibernate.ddl-auto=validate","spring.jpa.open-in-view=false",
        "spring.sql.init.mode=never","spring.data.jpa.repositories.bootstrap-mode=default",
        "spring.datasource.hikari.connection-timeout=5000"})
class RemainingCrudOracleIntegrationTests {
    private static final String USER="HEARINGHEALTHCARE_TEST";
    private static final String URL="jdbc:oracle:thin:@//localhost:1521/FREEPDB1";

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        String password=System.getenv("HEARING_TEST_DB_PASSWORD");
        if(password==null||password.isBlank()) throw new IllegalStateException("HEARING_TEST_DB_PASSWORD must be set for test-only Oracle");
        registry.add("spring.datasource.url",()->URL);
        registry.add("spring.datasource.username",()->USER);
        registry.add("spring.datasource.password",()->password);
        registry.add("spring.datasource.driver-class-name",()->"oracle.jdbc.OracleDriver");
    }

    @Autowired DataSource dataSource;
    @Autowired EntityManager em;
    @Autowired PlatformTransactionManager tx;
    @Autowired MemberRepository members;
    @Autowired HearingAidRepository aids;
    @Autowired HearingAidSettingRepository settings;
    @Autowired NoticeRepository notices;
    @Autowired FaqRepository faqs;
    @Autowired CompanyInfoRepository companies;
    @Autowired InquiryRepository inquiries;
    @Autowired InquiryAnswerRepository answers;
    @Autowired MlAnalysisResultRepository analyses;
    @Autowired RecommendationRepository recommendations;
    @Autowired NoticeService noticeService;
    @Autowired FaqService faqService;
    @Autowired CompanyInfoService companyService;
    @Autowired InquiryService inquiryService;
    @Autowired MlAnalysisService analysisService;
    @Autowired RecommendationService recommendationService;
    @Autowired JsonMapper mapper;
    private List<Long> baseline;

    @BeforeEach void verifyTestSchema() {
        try(var connection=dataSource.getConnection();
            var statement=connection.prepareStatement("""
                    SELECT USER, SYS_CONTEXT('USERENV','CURRENT_SCHEMA'), SYS_CONTEXT('USERENV','CON_NAME') FROM DUAL
                    """); var result=statement.executeQuery()) {
            assertTrue(result.next()); assertEquals(USER,result.getString(1));
            assertEquals(USER,result.getString(2)); assertEquals("FREEPDB1",result.getString(3));
        } catch(Exception e) { throw new IllegalStateException("Failed test-only schema verification",e); }
        baseline=counts();
    }

    @AfterEach void verifyCountsRestored() {
        if(baseline!=null) assertEquals(baseline,counts());
    }

    @Test void actualPublicContentCrudVisibilityDefaultsAndOrdering() {
        Long[] ids=new Long[11];
        rollback(() -> {
            ids[0]=members.saveAndFlush(member("ADMIN")).getMemberId();
            ids[1]=members.saveAndFlush(member("USER")).getMemberId();
            long admin=ids[0], user=ids[1];
            var notice1=noticeService.create(admin,new NoticeCreateRequest("notice1","body",null));
            var notice2=noticeService.create(admin,new NoticeCreateRequest("notice2","body","PUBLISHED"));
            var noticeHidden=noticeService.create(admin,new NoticeCreateRequest("hidden","body","HIDDEN"));
            ids[2]=Long.valueOf(notice1.noticeId()); ids[3]=Long.valueOf(notice2.noticeId()); ids[4]=Long.valueOf(noticeHidden.noticeId());
            em.flush(); em.clear();
            assertEquals("PUBLISHED",noticeService.get(null,ids[2]).status());
            assertEquals("body",noticeService.get(null,ids[2]).content());
            assertEquals(notice1.createdAt(),notice1.updatedAt());
            // Fix only these fixtures' timestamps to exercise the exact deterministic tie-break.
            LocalDateTime tie=now().minusDays(1);
            notices.findById(ids[2]).orElseThrow().setCreatedAt(tie);
            notices.findById(ids[3]).orElseThrow().setCreatedAt(tie);
            em.flush(); em.clear();
            assertEquals(List.of(notice2.noticeId(),notice1.noticeId()), noticeService.list(null).stream()
                    .map(NoticeResponse::noticeId).filter(id->List.of(notice1.noticeId(),notice2.noticeId(),noticeHidden.noticeId()).contains(id)).toList());
            assertTrue(noticeService.list(admin).stream().anyMatch(r->r.noticeId().equals(noticeHidden.noticeId())));
            error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->noticeService.get(user,ids[4]));
            assertEquals("HIDDEN",noticeService.get(admin,ids[4]).status());
            noticeService.patch(admin,ids[4],new NoticePatchRequest(null,null,"PUBLISHED"));
            notices.findById(ids[4]).orElseThrow().setCreatedAt(tie.minusDays(1));
            em.flush(); em.clear();
            assertEquals(List.of(notice2.noticeId(),notice1.noticeId(),noticeHidden.noticeId()),noticeService.list(null).stream()
                    .map(NoticeResponse::noticeId).filter(id->List.of(notice1.noticeId(),notice2.noticeId(),noticeHidden.noticeId()).contains(id)).toList());
            noticeService.patch(admin,ids[4],new NoticePatchRequest(null,null,"HIDDEN"));
            LocalDateTime before=noticeService.get(admin,ids[2]).updatedAt();
            assertEquals(before,noticeService.patch(admin,ids[2],new NoticePatchRequest("notice1",null,null)).updatedAt());
            noticeService.patch(admin,ids[2],new NoticePatchRequest("edited","edited body","HIDDEN"));
            em.flush(); em.clear();
            assertEquals("edited",noticeService.get(admin,ids[2]).title());
            assertEquals("edited body",noticeService.get(admin,ids[2]).content());
            error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->noticeService.get(null,ids[2]));
            error(HttpStatus.FORBIDDEN,"FORBIDDEN",()->noticeService.delete(user,ids[2]));
            assertTrue(notices.existsById(ids[2]));

            var faq1=faqService.create(admin,new FaqCreateRequest("OTHER","q1","a1",null,null));
            var faq2=faqService.create(admin,new FaqCreateRequest("ACCOUNT","q2","a2",0,null));
            var faqHidden=faqService.create(admin,new FaqCreateRequest("AI_ML","hidden","a",1,"HIDDEN"));
            ids[5]=Long.valueOf(faq1.faqId()); ids[6]=Long.valueOf(faq2.faqId()); ids[7]=Long.valueOf(faqHidden.faqId());
            em.flush(); em.clear();
            assertEquals(0,faqService.get(null,ids[5]).displayOrder());
            assertEquals("PUBLISHED",faqService.get(null,ids[5]).status());
            assertEquals("a1",faqService.get(null,ids[5]).answer());
            assertEquals(List.of(faq1.faqId(),faq2.faqId()),faqService.list(user).stream()
                    .map(FaqResponse::faqId).filter(id->List.of(faq1.faqId(),faq2.faqId(),faqHidden.faqId()).contains(id)).toList());
            assertTrue(faqService.list(admin).stream().anyMatch(r->r.faqId().equals(faqHidden.faqId())));
            error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->faqService.get(null,ids[7]));
            assertEquals(faq1.updatedAt(),faqService.patch(admin,ids[5],new FaqPatchRequest(null,"q1",null,null,null)).updatedAt());
            faqService.patch(admin,ids[5],new FaqPatchRequest("HEARING_AID","edited","new answer",3,"PUBLISHED"));
            em.flush(); em.clear();
            var changedFaq=faqService.get(null,ids[5]);
            assertEquals("HEARING_AID",changedFaq.category()); assertEquals("new answer",changedFaq.answer());
            assertEquals(3,changedFaq.displayOrder()); assertEquals("edited",changedFaq.question());
            assertEquals(List.of(faq2.faqId(),faq1.faqId()),faqService.list(null).stream()
                    .map(FaqResponse::faqId).filter(id->List.of(faq1.faqId(),faq2.faqId()).contains(id)).toList());

            var company1=companyService.create(admin,new CompanyInfoCreateRequest("section1","body",null,null));
            var company2=companyService.create(admin,new CompanyInfoCreateRequest("section2","body",0,null));
            var companyHidden=companyService.create(admin,new CompanyInfoCreateRequest("hidden","body",1,"HIDDEN"));
            ids[8]=Long.valueOf(company1.companyInfoId()); ids[9]=Long.valueOf(company2.companyInfoId()); ids[10]=Long.valueOf(companyHidden.companyInfoId());
            em.flush(); em.clear();
            assertEquals(0,companyService.get(null,ids[8]).displayOrder()); assertEquals("PUBLISHED",companyService.get(null,ids[8]).status());
            assertEquals("body",companyService.get(null,ids[8]).content());
            assertEquals(List.of(company1.companyInfoId(),company2.companyInfoId()),companyService.list(null).stream()
                    .map(CompanyInfoResponse::companyInfoId).filter(id->List.of(company1.companyInfoId(),company2.companyInfoId(),companyHidden.companyInfoId()).contains(id)).toList());
            assertTrue(companyService.list(admin).stream().anyMatch(r->r.companyInfoId().equals(companyHidden.companyInfoId())));
            error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->companyService.get(user,ids[10]));
            assertEquals(company1.updatedAt(),companyService.patch(admin,ids[8],new CompanyInfoPatchRequest("section1",null,null,null)).updatedAt());
            companyService.patch(admin,ids[8],new CompanyInfoPatchRequest("edited","new body",5,"PUBLISHED"));
            em.flush(); em.clear();
            assertEquals("new body",companyService.get(null,ids[8]).content());
            assertEquals(5,companyService.get(null,ids[8]).displayOrder());
            assertEquals(List.of(company2.companyInfoId(),company1.companyInfoId()),companyService.list(null).stream()
                    .map(CompanyInfoResponse::companyInfoId).filter(id->List.of(company1.companyInfoId(),company2.companyInfoId()).contains(id)).toList());
            error(HttpStatus.FORBIDDEN,"FORBIDDEN",()->companyService.delete(user,ids[8]));
            assertTrue(companies.existsById(ids[8]));
            for(int i=2;i<=4;i++) noticeService.delete(admin,ids[i]);
            for(int i=5;i<=7;i++) faqService.delete(admin,ids[i]);
            for(int i=8;i<=10;i++) companyService.delete(admin,ids[i]);
            em.flush(); em.clear();
            for(int i=2;i<=4;i++) assertFalse(notices.existsById(ids[i]));
            for(int i=5;i<=7;i++) assertFalse(faqs.existsById(ids[i]));
            for(int i=8;i<=10;i++) assertFalse(companies.existsById(ids[i]));
        });
        independent().executeWithoutResult(s->{
            assertFalse(members.existsById(ids[0])); assertFalse(members.existsById(ids[1]));
            for(int i=2;i<=4;i++) assertFalse(notices.existsById(ids[i]));
            for(int i=5;i<=7;i++) assertFalse(faqs.existsById(ids[i]));
            for(int i=8;i<=10;i++) assertFalse(companies.existsById(ids[i]));
        });
    }

    @Test void actualInquiryAnswerStateOwnershipAndOneAnswerConstraint() {
        Long[] ids=new Long[5];
        rollback(()->{
            ids[0]=members.saveAndFlush(member("USER")).getMemberId();
            ids[1]=members.saveAndFlush(member("ADMIN")).getMemberId();
            ids[2]=members.saveAndFlush(member("USER")).getMemberId();
            long owner=ids[0], admin=ids[1], other=ids[2];
            var inquiry=inquiryService.create(owner,new InquiryCreateRequest("ACCOUNT","title","body"));
            ids[3]=Long.valueOf(inquiry.inquiryId()); long id=ids[3];
            em.flush(); em.clear();
            assertEquals("WAITING",inquiryService.get(owner,id).status());
            assertTrue(inquiryService.list(admin).stream().anyMatch(r->r.inquiryId().equals(inquiry.inquiryId())));
            assertEquals(List.of(inquiry.inquiryId()),inquiryService.list(owner).stream().map(InquiryResponse::inquiryId).toList());
            assertTrue(inquiryService.list(other).isEmpty());
            error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->inquiryService.get(other,id));
            error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->inquiryService.delete(other,id));
            error(HttpStatus.FORBIDDEN,"FORBIDDEN",()->inquiryService.createAnswer(owner,id,new InquiryAnswerRequest("bad")));
            assertEquals(inquiry.updatedAt(),inquiryService.patch(owner,id,new InquiryPatchRequest(null,"title",null)).updatedAt());
            inquiryService.patch(owner,id,new InquiryPatchRequest("OTHER","edited",null));
            em.flush(); em.clear();
            assertEquals("edited",inquiryService.get(owner,id).title());
            assertEquals("body",inquiryService.get(owner,id).content());
            var answer=inquiryService.createAnswer(admin,id,new InquiryAnswerRequest("answer"));
            ids[4]=Long.valueOf(answer.answerId());
            em.flush(); em.clear();
            assertEquals("ANSWERED",inquiryService.get(owner,id).status());
            assertNull(inquiryService.getAnswer(owner,id).memberId());
            assertEquals(Long.toString(admin),inquiryService.getAnswer(admin,id).memberId());
            error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->inquiryService.getAnswer(other,id));
            error(HttpStatus.CONFLICT,"INQUIRY_ALREADY_ANSWERED",()->inquiryService.patch(owner,id,new InquiryPatchRequest(null,"blocked",null)));
            error(HttpStatus.CONFLICT,"INQUIRY_ALREADY_ANSWERED",()->inquiryService.delete(owner,id));
            error(HttpStatus.CONFLICT,"INQUIRY_ALREADY_ANSWERED",()->inquiryService.createAnswer(admin,id,new InquiryAnswerRequest("duplicate")));
            assertEquals("edited",inquiryService.get(owner,id).title());
            assertEquals(answer.updatedAt(),inquiryService.patchAnswer(admin,id,new InquiryAnswerRequest("answer")).updatedAt());
            inquiryService.patchAnswer(admin,id,new InquiryAnswerRequest("changed"));
            em.flush(); em.clear();
            assertEquals("changed",inquiryService.getAnswer(owner,id).content());
            assertEquals("ANSWERED",inquiryService.get(owner,id).status());
            inquiryService.deleteAnswer(admin,id);
            em.flush(); em.clear();
            assertEquals("WAITING",inquiryService.get(owner,id).status());
            assertFalse(answers.existsById(ids[4])); assertTrue(answers.findByInquiryId(id).isEmpty());
            inquiryService.delete(owner,id);
            assertFalse(inquiries.existsById(id));
        });
        independent().executeWithoutResult(s->{
            for(int i=0;i<3;i++) assertFalse(members.existsById(ids[i]));
            assertFalse(inquiries.existsById(ids[3])); assertFalse(answers.existsById(ids[4]));
        });
    }

    @Test void actualInquiryUniqueConstraintAndRollback() {
        Long[] ids=new Long[4];
        rollback(()->{
            ids[0]=members.saveAndFlush(member("USER")).getMemberId();
            ids[1]=members.saveAndFlush(member("ADMIN")).getMemberId();
            var inquiry=inquiryService.create(ids[0],new InquiryCreateRequest("OTHER","fixture","body"));
            ids[2]=Long.valueOf(inquiry.inquiryId());
            var answer=inquiryService.createAnswer(ids[1],ids[2],new InquiryAnswerRequest("answer"));
            ids[3]=Long.valueOf(answer.answerId());
            InquiryAnswer duplicate=new InquiryAnswer(); duplicate.setInquiryId(ids[2]); duplicate.setMemberId(ids[1]);
            duplicate.setContent("duplicate"); duplicate.setCreatedAt(now()); duplicate.setUpdatedAt(now());
            var failure=assertThrows(DataIntegrityViolationException.class,()->answers.saveAndFlush(duplicate));
            boolean matched=false;
            for(Throwable cause=failure;cause!=null;cause=cause.getCause()) {
                if(cause instanceof SQLException sql && sql.getErrorCode()==1 && sql.getMessage()!=null
                        && sql.getMessage().toUpperCase(java.util.Locale.ROOT).contains("UNIQUE_INQUIRY_ANSWERS_57")) {matched=true; break;}
            }
            assertTrue(matched,"Expected Oracle one-answer UNIQUE");
        });
        independent().executeWithoutResult(s->{
            assertFalse(members.existsById(ids[0])); assertFalse(members.existsById(ids[1]));
            assertFalse(inquiries.existsById(ids[2])); assertFalse(answers.existsById(ids[3]));
        });
    }

    @Test void actualInquiryAnswerRollbackAfterChildDml() {
        Long[] ids=new Long[4];
        independent().executeWithoutResult(s->{
            ids[0]=members.saveAndFlush(member("USER")).getMemberId();
            ids[1]=members.saveAndFlush(member("ADMIN")).getMemberId();
            ids[2]=Long.valueOf(inquiryService.create(ids[0],new InquiryCreateRequest("OTHER","fixture","body")).inquiryId());
        });
        try {
            var failing=org.mockito.Mockito.mock(InquiryRepository.class,org.mockito.AdditionalAnswers.delegatesTo(inquiries));
            var forced=new IllegalStateException("test-only parent flush failure");
            org.mockito.Mockito.doAnswer(invocation->{
                em.flush(); em.clear();
                assertTrue(answers.findByInquiryId(ids[2]).isPresent());
                throw forced;
            }).when(failing).flush();
            var failureService=new InquiryService(failing,answers,members);
            assertSame(forced,assertThrows(IllegalStateException.class,()->independent().executeWithoutResult(s->
                    failureService.createAnswer(ids[1],ids[2],new InquiryAnswerRequest("answer")))));
            independent().executeWithoutResult(s->{
                assertEquals("WAITING",inquiries.findById(ids[2]).orElseThrow().getStatus());
                assertTrue(answers.findByInquiryId(ids[2]).isEmpty());
            });
            ids[3]=Long.valueOf(inquiryService.createAnswer(ids[1],ids[2],new InquiryAnswerRequest("committed")).answerId());
            org.mockito.Mockito.doAnswer(invocation->{
                em.flush(); em.clear();
                assertFalse(answers.existsById(ids[3])); throw forced;
            }).when(failing).flush();
            assertSame(forced,assertThrows(IllegalStateException.class,()->independent().executeWithoutResult(s->
                    failureService.deleteAnswer(ids[1],ids[2]))));
            independent().executeWithoutResult(s->{
                assertEquals("ANSWERED",inquiries.findById(ids[2]).orElseThrow().getStatus());
                assertEquals("committed",answers.findById(ids[3]).orElseThrow().getContent());
            });
        } finally {
            cleanupInquiry(ids[2],ids[0],ids[1]);
        }
        independent().executeWithoutResult(s->{
            assertTrue(answers.findByInquiryId(ids[2]).isEmpty()); assertFalse(inquiries.existsById(ids[2]));
            assertFalse(members.existsById(ids[0])); assertFalse(members.existsById(ids[1]));
            if(ids[3]!=null) assertFalse(answers.existsById(ids[3]));
        });
    }

    @Test void actualIndependentAdminAnswerRaceAndOwnerChange() throws Exception {
        Long[] ids=new Long[4];
        independent().executeWithoutResult(s->{
            ids[0]=members.saveAndFlush(member("USER")).getMemberId();
            ids[1]=members.saveAndFlush(member("ADMIN")).getMemberId();
            ids[2]=members.saveAndFlush(member("ADMIN")).getMemberId();
            ids[3]=Long.valueOf(inquiryService.create(ids[0],new InquiryCreateRequest("OTHER","fixture","body")).inquiryId());
        });
        ExecutorService pool=Executors.newFixedThreadPool(3);
        CountDownLatch held=new CountDownLatch(1), attempted=new CountDownLatch(2), release=new CountDownLatch(1);
        try {
            Future<?> first=pool.submit(()->independent().executeWithoutResult(s->{
                inquiryService.createAnswer(ids[1],ids[3],new InquiryAnswerRequest("first"));
                held.countDown(); await(release);
            }));
            assertTrue(held.await(10,TimeUnit.SECONDS));
            Future<?> second=pool.submit(()->{attempted.countDown(); error(HttpStatus.CONFLICT,"INQUIRY_ALREADY_ANSWERED",
                    ()->inquiryService.createAnswer(ids[2],ids[3],new InquiryAnswerRequest("second")));});
            Future<?> owner=pool.submit(()->{attempted.countDown(); error(HttpStatus.CONFLICT,"INQUIRY_ALREADY_ANSWERED",
                    ()->inquiryService.patch(ids[0],ids[3],new InquiryPatchRequest(null,"blocked",null)));});
            assertTrue(attempted.await(5,TimeUnit.SECONDS));
            assertThrows(TimeoutException.class,()->second.get(300,TimeUnit.MILLISECONDS));
            assertThrows(TimeoutException.class,()->owner.get(300,TimeUnit.MILLISECONDS));
            release.countDown(); first.get(10,TimeUnit.SECONDS); second.get(10,TimeUnit.SECONDS); owner.get(10,TimeUnit.SECONDS);
            independent().executeWithoutResult(s->{
                assertEquals("ANSWERED",inquiries.findById(ids[3]).orElseThrow().getStatus());
                assertEquals("fixture",inquiries.findById(ids[3]).orElseThrow().getTitle());
                assertEquals("first",answers.findByInquiryId(ids[3]).orElseThrow().getContent());
            });
        } finally {
            release.countDown();
            terminate(pool);
            cleanupInquiry(ids[3],ids[0],ids[1],ids[2]);
        }
        independent().executeWithoutResult(s->{
            assertTrue(answers.findByInquiryId(ids[3]).isEmpty()); assertFalse(inquiries.existsById(ids[3]));
            for(int i=0;i<3;i++) assertFalse(members.existsById(ids[i]));
        });
    }

    @Test void actualAnalysisRecommendationReadReferenceAndDelete() {
        Long[] ids=new Long[7];
        rollback(()->{
            ids[0]=members.saveAndFlush(member("USER")).getMemberId();
            ids[1]=members.saveAndFlush(member("USER")).getMemberId();
            ids[2]=aids.saveAndFlush(aid(ids[0])).getHearingAidId();
            ids[3]=settings.saveAndFlush(setting(ids[2])).getSettingId();
            ids[4]=analyses.saveAndFlush(analysis(ids[0],ids[2],"HEARING_AID_SETTING_RECOMMENDATION")).getAnalysisId();
            ids[5]=analyses.saveAndFlush(analysis(ids[0],null,"HEARING_CHANGE_PREDICTION")).getAnalysisId();
            ids[6]=recommendations.saveAndFlush(recommendation(ids[4],ids[2],ids[3])).getRecommendationId();
            em.flush(); em.clear();
            assertEquals(2,analysisService.list(ids[0],null).size());
            assertEquals(List.of(ids[4].toString()),analysisService.list(ids[0],"HEARING_AID_SETTING_RECOMMENDATION").stream().map(MlAnalysisResponse::analysisId).toList());
            var stored=analysisService.get(ids[0],ids[4]);
            assertEquals("v1",stored.modelVersion()); assertTrue(stored.inputData().isObject()); assertTrue(stored.resultData().isObject());
            assertEquals(1,stored.inputData().get("fixture").intValue());
            assertNull(analysisService.get(ids[0],ids[5]).hearingAidId());
            error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->analysisService.get(ids[1],ids[4]));
            error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->analysisService.delete(ids[1],ids[4]));
            var rec=recommendationService.get(ids[0],ids[6]);
            assertEquals(ids[4].toString(),rec.analysisId()); assertEquals(ids[2].toString(),rec.hearingAidId()); assertEquals(ids[3].toString(),rec.settingId());
            assertEquals(0,BigDecimal.TEN.compareTo(rec.volumeLevel()));
            assertEquals(1,recommendationService.list(ids[0],ids[2]).size());
            assertEquals(1,recommendationService.list(ids[0],null).size());
            assertTrue(recommendationService.list(ids[1],null).isEmpty());
            error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->recommendationService.get(ids[1],ids[6]));
            error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->recommendationService.list(ids[1],ids[2]));
            error(HttpStatus.CONFLICT,"RESOURCE_IN_USE",()->settingService.delete(ids[0],ids[2],ids[3]));
            analysisService.delete(ids[0],ids[4]); analysisService.delete(ids[0],ids[5]);
            em.flush(); em.clear();
            assertFalse(recommendations.existsById(ids[6])); assertFalse(analyses.existsById(ids[4])); assertFalse(analyses.existsById(ids[5]));
            assertTrue(settings.existsById(ids[3])); assertTrue(aids.existsById(ids[2]));
        });
        independent().executeWithoutResult(s->{
            assertFalse(members.existsById(ids[0])); assertFalse(members.existsById(ids[1]));
            assertFalse(aids.existsById(ids[2])); assertFalse(settings.existsById(ids[3]));
            assertFalse(analyses.existsById(ids[4])); assertFalse(analyses.existsById(ids[5])); assertFalse(recommendations.existsById(ids[6]));
        });
    }

    @Autowired HearingAidSettingService settingService;

    @Test void actualAnalysisDeleteRollbackAndConcurrentDeletion() throws Exception {
        Long[] ids=new Long[4];
        independent().executeWithoutResult(s->{
            ids[0]=members.saveAndFlush(member("USER")).getMemberId();
            ids[1]=aids.saveAndFlush(aid(ids[0])).getHearingAidId();
            ids[2]=analyses.saveAndFlush(analysis(ids[0],ids[1],"HEARING_AID_SETTING_RECOMMENDATION")).getAnalysisId();
            ids[3]=recommendations.saveAndFlush(recommendation(ids[2],ids[1],null)).getRecommendationId();
        });
        ExecutorService pool=Executors.newFixedThreadPool(2);
        CountDownLatch held=new CountDownLatch(1), attempted=new CountDownLatch(1), release=new CountDownLatch(1);
        try {
            var failing=org.mockito.Mockito.mock(MlAnalysisResultRepository.class,org.mockito.AdditionalAnswers.delegatesTo(analyses));
            var forced=new IllegalStateException("test-only analysis deletion failure");
            org.mockito.Mockito.doAnswer(invocation->{
                em.flush(); em.clear();
                assertFalse(recommendations.existsById(ids[3])); assertTrue(analyses.existsById(ids[2]));
                throw forced;
            }).when(failing).delete(org.mockito.ArgumentMatchers.any(MlAnalysisResult.class));
            var failureService=new MlAnalysisService(members,aids,settings,failing,recommendations,mapper, mock(MlAnalysisInputService.class), mock(MlAnalysisSaveService.class), mock(MlResponseValidator.class), mock(FastApiClient.class), new kim.boot.hearinghealthcare.common.ExecutionGate());
            assertSame(forced,assertThrows(IllegalStateException.class,()->independent().executeWithoutResult(s->
                    failureService.delete(ids[0],ids[2]))));
            independent().executeWithoutResult(s->{
                assertTrue(analyses.existsById(ids[2])); assertTrue(recommendations.existsById(ids[3]));
                assertNull(recommendationService.get(ids[0],ids[3]).settingId());
            });
            Future<?> first=pool.submit(()->independent().executeWithoutResult(s->{
                analysisService.delete(ids[0],ids[2]); held.countDown(); await(release);
            }));
            assertTrue(held.await(10,TimeUnit.SECONDS));
            Future<?> second=pool.submit(()->{attempted.countDown(); error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",
                    ()->analysisService.delete(ids[0],ids[2]));});
            assertTrue(attempted.await(5,TimeUnit.SECONDS));
            assertThrows(TimeoutException.class,()->second.get(300,TimeUnit.MILLISECONDS));
            release.countDown(); first.get(10,TimeUnit.SECONDS); second.get(10,TimeUnit.SECONDS);
            independent().executeWithoutResult(s->{
                assertFalse(analyses.existsById(ids[2])); assertFalse(recommendations.existsById(ids[3])); assertTrue(aids.existsById(ids[1]));
            });
        } finally {
            release.countDown();
            terminate(pool);
            independent().executeWithoutResult(s->{
                if(recommendations.existsById(ids[3])) recommendations.deleteById(ids[3]);
                recommendations.flush();
                if(analyses.existsById(ids[2])) analyses.deleteById(ids[2]);
                analyses.flush(); aids.deleteById(ids[1]); aids.flush(); members.deleteById(ids[0]); members.flush();
            });
        }
        independent().executeWithoutResult(s->{
            assertFalse(members.existsById(ids[0])); assertFalse(aids.existsById(ids[1]));
            assertFalse(analyses.existsById(ids[2])); assertFalse(recommendations.existsById(ids[3]));
        });
    }

    private void cleanupInquiry(Long inquiryId,Long... memberIds) {
        independent().executeWithoutResult(s->{
            answers.findByInquiryId(inquiryId).ifPresent(a->answers.delete(a)); answers.flush();
            if(inquiries.existsById(inquiryId)) inquiries.deleteById(inquiryId); inquiries.flush();
            for(Long id:memberIds) members.deleteById(id); members.flush();
        });
    }
    private List<Long> counts() {
        return independent().execute(s->List.of(members.count(),aids.count(),settings.count(),notices.count(),faqs.count(),
                companies.count(),inquiries.count(),answers.count(),analyses.count(),recommendations.count()));
    }
    private TransactionTemplate independent() {
        TransactionTemplate template=new TransactionTemplate(tx); template.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        template.setTimeout(30); return template;
    }
    private void rollback(Runnable work) {
        independent().executeWithoutResult(s->{work.run();s.setRollbackOnly();});
    }
    private static Member member(String role) {
        String token=token(); Member row=new Member(); row.setLoginId("remaining_"+token);
        row.setPasswordHash("TEST_ONLY_SECRET_VALUE_NOT_USED_FOR_AUTHENTICATION"); row.setMemberName("fixture");
        row.setEmail(token+"@example.test"); row.setRole(role); row.setCreatedAt(now()); row.setUpdatedAt(now()); return row;
    }
    private static HearingAid aid(Long member) {
        var row=new HearingAid(); row.setMemberId(member); row.setManufacturer("fixture"); row.setModelName("fixture");
        row.setEarSide("LEFT"); row.setStatus("ACTIVE"); row.setCreatedAt(now()); row.setUpdatedAt(now()); return row;
    }
    private static HearingAidSetting setting(Long aid) {
        var row=new HearingAidSetting(); row.setHearingAidId(aid); row.setVolumeLevel(BigDecimal.TEN);
        row.setNoiseReductionLevel(BigDecimal.TEN); row.setSettingAt(now()); row.setCreatedAt(now()); return row;
    }
    private static MlAnalysisResult analysis(Long member,Long aid,String type) {
        var row=new MlAnalysisResult(); row.setMemberId(member); row.setHearingAidId(aid); row.setAnalysisType(type);
        row.setLearningType("SUPERVISED"); row.setAnalysisKey(token()+token()); row.setModelVersion("v1");
        row.setInputData("{\"fixture\":1}"); row.setResultData("{\"score\":0.5}"); row.setDataSource("SYNTHETIC");
        row.setAnalyzedAt(now()); row.setCreatedAt(now()); return row;
    }
    private static Recommendation recommendation(Long analysis,Long aid,Long setting) {
        var row=new Recommendation(); row.setAnalysisId(analysis); row.setHearingAidId(aid); row.setSettingId(setting);
        row.setRecommendationKey(token()+token()); row.setVolumeLevel(BigDecimal.TEN);
        row.setNoiseReductionLevel(BigDecimal.TEN); row.setCreatedAt(now()); return row;
    }
    private static String token() {return UUID.randomUUID().toString().replace("-","");}
    private static LocalDateTime now() {return LocalDateTime.now(ZoneId.of("Asia/Seoul")).truncatedTo(ChronoUnit.MICROS);}
    private static void error(HttpStatus status,String reason,org.junit.jupiter.api.function.Executable action) {
        var exception=assertThrows(ResponseStatusException.class,action); assertEquals(status,exception.getStatusCode()); assertEquals(reason,exception.getReason());
    }
    private static void await(CountDownLatch latch) {
        try { if(!latch.await(15,TimeUnit.SECONDS)) throw new IllegalStateException("Oracle lock coordination timeout"); }
        catch(InterruptedException e){Thread.currentThread().interrupt(); throw new IllegalStateException(e);}
    }
    private static void terminate(ExecutorService pool) throws InterruptedException {
        pool.shutdown();
        if(!pool.awaitTermination(20,TimeUnit.SECONDS)) {pool.shutdownNow();assertTrue(pool.awaitTermination(20,TimeUnit.SECONDS));}
    }
}
