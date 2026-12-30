package com.springboot.service;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.domain.Review;
import com.springboot.repository.ReviewRepository;

@Service
public class ReviewService {

	@Autowired
	private ReviewRepository reviewRepository;

	// 별점 요약(평균은 소수 첫째 자리까지, 리뷰 수). 화면에서 summary.average / summary.count 로 사용
	public record RatingSummary(double average, long count) {
		public RatingSummary {
			average = Math.round(average * 10) / 10.0;
		}
		// 별 5개 중 채울 개수(반올림)
		public int stars() {
			return (int) Math.round(average);
		}
	}

	public List<Review> getReviews(String bookId) {
		return reviewRepository.findByBookIdOrderByIdDesc(bookId);
	}

	public boolean hasReviewed(String bookId, String writerid) {
		return writerid != null && reviewRepository.existsByBookIdAndWriterid(bookId, writerid);
	}

	public Review getReviewById(Long id) {
		return reviewRepository.findById(id).orElseThrow(() -> new NoSuchElementException("error.review.notFound"));
	}

	// 리뷰 등록: 이미 쓴 회원이면 예외(화면에서는 폼을 숨기지만 직접 요청 대비)
	@Transactional
	public Review addReview(String bookId, String writerid, String writer, int rating, String content) {
		if (hasReviewed(bookId, writerid))
			throw new IllegalStateException("error.review.duplicate");
		return reviewRepository.save(Review.builder().bookId(bookId).writerid(writerid).writer(writer)
				.rating(rating).content(content).build());
	}

	@Transactional
	public void deleteReview(Long id) {
		reviewRepository.deleteById(id);
	}

	// 한 도서의 별점 요약(리뷰가 없으면 null)
	public RatingSummary summarize(String bookId) {
		return summarize(List.of(bookId)).get(bookId);
	}

	// 여러 도서의 별점 요약: 도서ID → 요약(리뷰가 없는 도서는 Map 에 없음)
	public Map<String, RatingSummary> summarize(Collection<String> bookIds) {
		Map<String, RatingSummary> result = new HashMap<>();
		if (bookIds == null || bookIds.isEmpty()) return result;
		for (Object[] row : reviewRepository.summarizeByBookIds(bookIds))
			result.put((String) row[0], new RatingSummary(((Number) row[1]).doubleValue(), ((Number) row[2]).longValue()));
		return result;
	}
}
