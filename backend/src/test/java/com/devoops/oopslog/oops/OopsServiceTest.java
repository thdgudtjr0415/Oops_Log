package com.devoops.oopslog.oops;

import com.devoops.oopslog.oops.command.dto.OopsCommandCreateDTO;
import com.devoops.oopslog.oops.command.service.OopsCommandService;
import com.devoops.oopslog.oops.query.dto.OopsQueryDTO;
import com.devoops.oopslog.oops.query.dto.OopsQuerySelectDTO;
import com.devoops.oopslog.oops.query.service.OopsQueryService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
@Rollback
public class OopsServiceTest {
    private OopsQueryService oopsQueryService;
    private OopsCommandService oopsCommandService;

    @Autowired
    public OopsServiceTest(OopsQueryService oopsQueryService, OopsCommandService oopsCommandService) {
        this.oopsQueryService = oopsQueryService;
        this.oopsCommandService = oopsCommandService;
    }

    @DisplayName("로그인하지 않으면 비공개 글은 목록에 나오지 않는다")
    @Test
    void anonymousSeesOnlyPublicRecords() {
        List<OopsQueryDTO> list = oopsQueryService.selectOopsList(null, null, null, 1, 100, null);

        assertThat(list).isNotEmpty();
        assertThat(list).allMatch(record -> record.getOopsIsPrivate().equals("N"));
    }

    @DisplayName("로그인하면 비공개 글은 본인 것만 나온다")
    @Test
    void memberSeesOnlyOwnPrivateRecords() {
        Long loginUserId = 2L; // 더미 데이터에서 비공개 글을 가진 회원

        List<OopsQueryDTO> list = oopsQueryService.selectOopsList(null, null, null, 1, 100, loginUserId);

        List<OopsQueryDTO> privateRecords = list.stream()
                .filter(record -> record.getOopsIsPrivate().equals("Y"))
                .toList();
        assertThat(privateRecords).isNotEmpty();
        assertThat(privateRecords).allMatch(record -> record.getOopsUserId().equals(loginUserId));
    }

    @DisplayName("Oops기록 작성 테스트")
    @Test
    void OopsInsertServiceTest() {
        OopsCommandCreateDTO oopsInsertRecord =
                new OopsCommandCreateDTO(
                        null, // oopsId
                        2L, // oopsUserId (더미 데이터에 있는 회원)
                        "N", // oopsIsPrivate
                        "title", // oopsTitle
                        "comment", // oopsContent
                        null, // oopsAIAnswer
                        LocalDateTime.now(), // oopsCreateDate
                        null, // oopsModifyDate
                        "N", // oopsIsDeleted
                        "name", // name
                        Arrays.asList(22L, 23L), // tagIds
                        Arrays.asList("만족", "감사"));
        OopsCommandCreateDTO oopsRecord = oopsCommandService.insertOops(oopsInsertRecord);
        System.out.println("생성된 oops기록: " + oopsRecord);

    }

    @DisplayName("oops기록 삭제 테스트")
    @Test
    void deleteOopsServiceTest() {
        oopsCommandService.deleteOops(10L);
    }
}
