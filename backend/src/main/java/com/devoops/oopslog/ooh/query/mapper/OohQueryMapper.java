package com.devoops.oopslog.ooh.query.mapper;

import com.devoops.oopslog.ooh.query.dto.OohMemIdDTO;
import com.devoops.oopslog.ooh.query.dto.OohQueryDTO;
import com.devoops.oopslog.ooh.query.dto.OohQuerySelectDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OohQueryMapper {

    List<OohQueryDTO> selectOohList(
            @Param("title") String title,
            @Param("content") String content,
            @Param("name") String name,
            @Param("limit") int limit,
            @Param("offset") int offset,
            @Param("loginUserId") Long loginUserId
    );

    int selectOohCount(
        @Param("title") String title,
        @Param("name") String name,
        @Param("content") String content,
        @Param("loginUserId") Long loginUserId
    );

    // oohId로 태그 id 목록 조회
    List<Long> selectTagIdsByOohId(@Param("oohId") Long oohId);

    OohQuerySelectDTO selectOohRecordByOohId(@Param("oohId") Long oohId,
        @Param("loginUserId") Long loginUserId);

    List<OohMemIdDTO> selectOohRecordByMemId(@Param("id") Long id,
        @Param("loginUserId") Long loginUserId);
}
