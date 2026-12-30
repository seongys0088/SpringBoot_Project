package com.springboot.domain;

import lombok.*;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString
@NoArgsConstructor
public class BoardFormDto {
	
	private Long id;
	private String writerid;
    // 게시판 입력값 검사(길이는 Board 엔티티의 컬럼 길이와 맞춤)
    // 작성자 이름은 서버에서 로그인한 회원 이름으로 채우므로(폼 입력 아님) 입력값 검사 없음
    private String writer;

    @NotBlank(message = "제목은 필수 입력 값입니다.")
    @Size(max = 100, message = "제목은 100자 이하로 입력해주세요.")
    private String title;

    @NotBlank(message = "내용은 필수 입력 값입니다.")
    private String content;
    private LocalDateTime createdDate;
    private LocalDateTime modifiedDate;
	
	

    public Board toEntity() {
        Board build = Board.builder()
                .id(id)
                .writerid(writerid)
                .writer(writer)
                .title(title)
                .content(content)
                .build();
        return build;
    }
   
    @Builder
    public BoardFormDto(Long id, String writerid, String writer, String title, String content, LocalDateTime createdDate, LocalDateTime modifiedDate) {
        this.id = id;
        this.writerid = writerid;
        this.writer = writer;
        this.title = title;
        this.content = content;
        this.createdDate = createdDate;
        this.modifiedDate = modifiedDate;
    }
}
