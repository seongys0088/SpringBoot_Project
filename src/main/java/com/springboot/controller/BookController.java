package com.springboot.controller;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.FileCopyUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.MatrixVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import com.springboot.validator.UnicodeTrimEditor;
import com.springboot.domain.Book;
import com.springboot.service.BookService;
import com.springboot.validator.BookValidator;
import com.springboot.validator.OnCreate;
import com.springboot.validator.UnitsInStockValidator;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.groups.Default;
import com.springboot.exception.CategoryException;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ExceptionHandler;
import com.springboot.exception.BookIdException;

@Controller
@RequestMapping(value = "/books")
public class BookController {

	@Autowired
	private BookService bookService;

	@Value("${file.uploadDir}")
	 String fileDir;
	
	
	//@Autowired	
	// private UnitsInStockValidator unitsInStockValidator;
	
	@Autowired
	 private BookValidator bookValidator; // BookValidator 인스턴스 선언
	
	@Autowired
	private com.springboot.service.ReviewService reviewService;

	// 도서 목록 정렬 종류(그 외 값은 기본 = 도서ID 순)
	private static final Set<String> SORTS = Set.of("default", "latest", "priceAsc", "priceDesc", "name");

		// 도서 목록 한 페이지에 보여줄 도서 수(한 줄에 3권 × 2줄)
	private static final int BOOK_PAGE_SIZE = 6;

	@GetMapping
	public String requestBookList(@RequestParam(value = "searchType", defaultValue = "all") String searchType,
			@RequestParam(value = "keyword", required = false) String keyword,
			@RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
			@RequestParam(value = "sort", defaultValue = "default") String sort, Model model) {
		// 검색 종류·정렬은 정해진 값만 허용(그 외는 전체 검색·기본 정렬), 키워드 앞뒤 공백 제거
		if (!Set.of("all", "name", "author", "publisher").contains(searchType)) searchType = "all";
		if (!SORTS.contains(sort)) sort = "default";
		keyword = (keyword == null) ? "" : keyword.strip();

		// 전체 페이지 수를 구한 뒤 페이지 번호를 1 ~ 마지막 페이지 사이로 맞춤(범위 밖 번호는 가까운 페이지로)
		int totalItems = bookService.countBooks(searchType, keyword);
		int totalPages = (totalItems + BOOK_PAGE_SIZE - 1) / BOOK_PAGE_SIZE;
		pageNum = Math.max(1, Math.min(pageNum, Math.max(totalPages, 1)));

		List<Book> list = bookService.getBookPage(searchType, keyword, sort, (pageNum - 1) * BOOK_PAGE_SIZE, BOOK_PAGE_SIZE);
		model.addAttribute("bookList", list);
		model.addAttribute("ratings", ratingsOf(list));   // 카드에 표시할 평균 별점
		model.addAttribute("sort", sort);
		model.addAttribute("searchType", searchType);
		model.addAttribute("keyword", keyword);
		model.addAttribute("currentPage", pageNum);
		model.addAttribute("totalPages", totalPages);
		model.addAttribute("totalItems", totalItems);
		return "books";
	}	
	/*
	@GetMapping("/all")   
	public String requestAllBooks(Model model) {
		List<Book> list = bookService.getAllBookList(); 
		model.addAttribute("bookList", list); 
		return "books";
	}
	*/
	
	@GetMapping("/all")   
	public ModelAndView requestAllBooks() {
		ModelAndView modelAndView = new ModelAndView(); 
		List<Book> list = bookService.getAllBookList();
		modelAndView.addObject("bookList", list); 
		modelAndView.setViewName("books"); 
		return modelAndView;
	}
	
	@GetMapping("/{category}") 	
	public String requestBooksByCategory(
	           @PathVariable("category") String bookCategory, Model model) {  
	    List<Book> booksByCategory =bookService.getBookListByCategory(bookCategory); 
	    
	    if (booksByCategory == null || booksByCategory.isEmpty()) {
			throw new CategoryException();
	    	//throw new IllegalArgumentException("도서ID가 인 해당 도서를 찾을 수 없습니다.");
	    	
		}
	   
	    model.addAttribute("bookList", booksByCategory); 
	    model.addAttribute("ratings", ratingsOf(booksByCategory));
	    return "books"; 
	 }
	
	@GetMapping("/filter/{bookFilter}")
	public String requestBooksByFilter(
	    @MatrixVariable(pathVar="bookFilter") Map<String,List<String>> bookFilter, Model model) {
	    Set<Book> booksByFiter = bookService.getBookListByFilter(bookFilter);
	    model.addAttribute("bookList", booksByFiter);
	    return "books";
	}
	
	// 도서ID → 별점 요약(리뷰가 있는 도서만)
	private java.util.Map<String, com.springboot.service.ReviewService.RatingSummary> ratingsOf(java.util.Collection<Book> books) {
		if (reviewService == null) return java.util.Map.of();
		return reviewService.summarize(books.stream().map(Book::getBookId).toList());
	}

	@GetMapping("/book") 
	public String requestBookById(@RequestParam("id") String bookId, Model model,
			org.springframework.security.core.Authentication authentication) {  
	   Book bookById = bookService.getBookById(bookId);
	   model.addAttribute("book", bookById );

	   // 리뷰: 목록 · 별점 요약 · 로그인 회원이 이미 썼는지(썼으면 작성 폼 대신 안내)
	   String loginId = (authentication != null && authentication.isAuthenticated()
			   && !"anonymousUser".equals(authentication.getName())) ? authentication.getName() : null;
	   model.addAttribute("reviews", reviewService.getReviews(bookId));
	   // 별점 요약은 숫자로만 넘김: 객체(record 등)를 넣으면 이 컨트롤러의 @InitBinder 가 BookValidator 를 붙여 오류
	   com.springboot.service.ReviewService.RatingSummary summary = reviewService.summarize(bookId);
	   if (summary != null) {
		   model.addAttribute("ratingAverage", summary.average());
		   model.addAttribute("ratingCount", summary.count());
		   model.addAttribute("ratingStars", summary.stars());
	   }
	   model.addAttribute("loginId", loginId);
	   model.addAttribute("hasReviewed", reviewService.hasReviewed(bookId, loginId));
	   model.addAttribute("isAdmin", authentication != null && authentication.getAuthorities().stream()
			   .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority())));
	   return "book";
	}
	
	 @GetMapping("/add")
	 public String requestAddBookForm(Model model) {
		 model.addAttribute("book", new Book()); //유효검사기 추가
		 return "addBook";
	 }
	 
	 
	 @PostMapping("/add")	  
	 // 등록: 기본 검사 + 등록 전용(OnCreate: 도서ID 중복) 검사
	 public String submitAddNewBook(@Validated({Default.class, OnCreate.class}) @ModelAttribute Book book,  BindingResult bindingResult) {
		 
		 // 이미지 파일 종류 검사(jpg·jpeg·png·gif만 허용)
		 checkBookImage(book.getBookImage(), bindingResult);

		 if(bindingResult.hasErrors())		
			 return "addBook";		
				 
		
		 
			// 이미지는 원래 파일 이름 대신 "도서ID.확장자"로 저장(다른 도서 이미지 덮어쓰기 방지)
			if (book.getBookImage() != null && !book.getBookImage().isEmpty()) {
				book.setFileName(saveBookImage(book.getBookImage(), book.getBookId()));
			}
		 
	      bookService.setNewBook(book); 
		 
		 
	      
	  
	      return "redirect:/books";
	 }
	
	
	 @GetMapping("/download")
	 public void downloadBookImage(@RequestParam("file") String paramKey,                         
		                         HttpServletResponse response) throws IOException {

		
		 // 경로 조작(../ 등)으로 업로드 폴더 밖의 파일을 내려받지 못하도록 파일 이름만 허용
		 if (paramKey == null || paramKey.isBlank() || paramKey.contains("..")
				 || paramKey.contains("/") || paramKey.contains("\\") || paramKey.contains(":")) {
	            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
	            return;
	     }

		Path baseDir = Paths.get(fileDir).toAbsolutePath().normalize();
		Path imagePath = baseDir.resolve(paramKey).normalize();
		if (!imagePath.startsWith(baseDir)) {   // 최종 경로가 업로드 폴더 안인지 한 번 더 확인
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			return;
		}
	    File imageFile = imagePath.toFile();

	    if (imageFile.isFile() == false) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
	    response.setStatus(HttpServletResponse.SC_OK);
	    response.setContentType("application/download");
	    response.setContentLength((int)imageFile.length());
	    response.setHeader("Content-disposition",
	    		ContentDisposition.attachment().filename(paramKey, StandardCharsets.UTF_8).build().toString());
	    try (OutputStream os = response.getOutputStream();
	         FileInputStream fis = new FileInputStream(imageFile)) {
	    	FileCopyUtils.copy(fis, os);
	    }
	        
    }
	 
	 // (이전의 @ModelAttribute addAttributes: 모든 요청마다 "addTitle" 을 넘겼지만 쓰는 화면이 없어 제거)
	 
	 @InitBinder
	 public void initBinder(WebDataBinder binder) {
		 //binder.setValidator(unitsInStockValidator); 
		binder.setValidator(bookValidator); 
		 // 문자 입력값 앞뒤의 모든 공백(NBSP, 전각 공백 포함)을 검사 전에 제거
		 // → 공백만 입력하면 빈 값이 되어 필수/길이 검사에서 막힘(가운데 공백·줄바꿈은 유지)
		 for (String field : new String[] {"bookId", "name", "author", "description", "publisher", "category", "releaseDate"}) {
			 binder.registerCustomEditor(String.class, field, new UnicodeTrimEditor());
		 }
		 binder.setAllowedFields("bookId","name","unitPrice","author","description","publisher","category",
	                            "unitsInStock","totalPages", "releaseDate", "condition", "bookImage");
	 }
	 
		
	 
	 
	 @ExceptionHandler(value={BookIdException.class}) 
	    public ModelAndView handleError(HttpServletRequest req, BookIdException exception) {
		   ModelAndView mav = new ModelAndView(); 
		   mav.addObject("invalidBookId", exception.getBookId()); 
		   mav.addObject("exception", exception); 
		   mav.addObject("url", req.getRequestURL()+"?"+req.getQueryString()); 
		   mav.setViewName("errorBook");
		   mav.setStatus(HttpStatus.NOT_FOUND);   // 없는 도서: 404
		   return mav; 
	   }   

	
	 @GetMapping("/update") 
		public String getUpdateBookForm(@ModelAttribute("updateBook") Book book, @RequestParam("id") String bookId, Model model) {
			Book bookById = bookService.getBookById(bookId);
			bookById.setCondition(normalizeCondition(bookById.getCondition()));   // 'new' → 'New' 로 맞춰 라디오가 선택되게
			model.addAttribute("book", bookById);
			return "updateForm";
		} 
		   
		// DB에 'new'처럼 대소문자가 다르게 저장된 상태값을 폼의 라디오 값(New/Old/E-Book)으로 맞춤
		private String normalizeCondition(String condition) {
			if (condition == null) return null;
			for (String value : new String[] {"New", "Old", "E-Book"}) {
				if (value.equalsIgnoreCase(condition.trim())) return value;
			}
			return condition;
		}

		@PostMapping("/update") 
		public String processUpdatewBookForm(@Valid @ModelAttribute("book") Book book, BindingResult bindingResult) {
			// 수정 대상 도서가 실제로 있는지 확인(없으면 BookIdException → 오류 페이지)
			Book existing = bookService.getBookById(book.getBookId());
			// fileName은 폼으로 받지 않으므로 기존 이미지 이름을 유지(오류로 다시 보여줄 때 이미지도 표시됨)
			book.setFileName(existing.getFileName());
			// 상태를 고르지 않고 저장하면 기존 상태 유지(라디오 미선택 시 null 로 덮어쓰지 않도록)
			if (book.getCondition() == null || book.getCondition().isBlank())
				book.setCondition(normalizeCondition(existing.getCondition()));

			// 등록과 같은 검사(도서ID 중복 검사만 제외: OnCreate 그룹) 실패 시 수정 화면으로 되돌아감
			checkBookImage(book.getBookImage(), bindingResult);   // 이미지 파일 종류 검사

			if (bindingResult.hasErrors())
				return "updateForm";

			// 새 이미지를 올린 경우에만 "도서ID.확장자"로 저장(안 올리면 기존 이미지 유지)
			if (book.getBookImage() != null && !book.getBookImage().isEmpty()) {
				book.setFileName(saveBookImage(book.getBookImage(), book.getBookId()));
			}
			bookService.setUpdateBook(book);
			return "redirect:/books";
		} 
		
		// 도서 이미지로 허용하는 확장자
		private static final Set<String> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif");

		// 업로드 파일의 확장자를 소문자로 반환(없으면 빈 문자열)
		private String imageExtension(MultipartFile file) {
			String original = file.getOriginalFilename();
			if (original == null) return "";
			int dot = original.lastIndexOf('.');
			return dot < 0 ? "" : original.substring(dot + 1).toLowerCase(java.util.Locale.ROOT);
		}

		// 이미지가 아닌 파일(.html, .exe 등)이 /images/ 로 그대로 열리지 않도록 확장자와 Content-Type 검사
		private void checkBookImage(MultipartFile file, BindingResult bindingResult) {
			if (file == null || file.isEmpty()) return;   // 이미지는 선택 사항
			String contentType = file.getContentType();
			if (!IMAGE_EXTENSIONS.contains(imageExtension(file))
					|| contentType == null || !contentType.startsWith("image/")) {
				// 메시지는 언어별 messages 파일의 bookImage.invalidType 키(없으면 기본 문구)
				bindingResult.rejectValue("bookImage", "bookImage.invalidType", "이미지는 jpg, jpeg, png, gif 파일만 올릴 수 있습니다.");
			}
		}

		// "도서ID.확장자" 이름으로 업로드 폴더에 저장하고 저장한 파일 이름을 반환
		// (도서ID는 검사를 통과한 ISBN+숫자 형식이라 경로 문자가 들어갈 수 없음)
		private String saveBookImage(MultipartFile file, String bookId) {
			String saveName = bookId + "." + imageExtension(file);
			try {
				file.transferTo(new File(fileDir, saveName));
			} catch (Exception e) {
				throw new RuntimeException("error.book.upload", e);
			}
			return saveName;
		}

		@PostMapping("/delete")   // 삭제는 CSRF 토큰이 담긴 POST 요청으로만(GET 링크로는 삭제 불가)
		   public String getDeleteBookForm(Model model, @RequestParam("id") String bookId) {
		      // 주문 내역이 있는 도서는 삭제 불가(삭제하면 주문 상세·수정 화면에서 도서 정보를 잃음)
		      if (bookService.isOrdered(bookId))
		    	  throw new IllegalStateException("error.book.ordered");
		      bookService.setDeleteBook(bookId);
		      return "redirect:/books";
		   } 
	  
}
