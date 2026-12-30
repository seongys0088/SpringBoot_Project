package com.springboot.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.springboot.domain.Review;

public interface ReviewRepository extends JpaRepository<Review, Long> {

	// 도서의 리뷰(최근 순)
	List<Review> findByBookIdOrderByIdDesc(String bookId);

	// 이미 이 도서에 리뷰를 썼는지(회원당 하나)
	boolean existsByBookIdAndWriterid(String bookId, String writerid);

	// 목록 화면용: 여러 도서의 [도서ID, 평균 별점, 리뷰 수]를 한 번의 쿼리로
	@Query("SELECT r.bookId, AVG(r.rating), COUNT(r) FROM Review r WHERE r.bookId IN :bookIds GROUP BY r.bookId")
	List<Object[]> summarizeByBookIds(@Param("bookIds") Collection<String> bookIds);
}
