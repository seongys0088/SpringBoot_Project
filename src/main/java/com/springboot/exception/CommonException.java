package com.springboot.exception;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice
public class CommonException {

   @Autowired
   private MessageSource messageSource;

   // 현재 언어의 문구. text 가 messages 파일의 키가 아니면(일반 문장) 그대로 사용
   private String msg(String text) {
     if (text == null) return null;
     String found = messageSource.getMessage(text, null, null, LocaleContextHolder.getLocale());
     return found != null ? found : text;
   }

   // 본인 글/계정이 아닌 경우 등 권한 없는 요청: 403(Forbidden)으로 응답
   @ExceptionHandler(AccessDeniedException.class)
   private ModelAndView handleAccessDenied(AccessDeniedException e) {
     ModelAndView modelAndView = new ModelAndView();
     modelAndView.addObject("errorTitle", msg("error.accessDenied"));
     modelAndView.addObject("exception", msg(e.getMessage()));
     modelAndView.setViewName("errorCommon");
     modelAndView.setStatus(HttpStatus.FORBIDDEN);
     return modelAndView;
   }

   // 업로드 파일이 크기 제한(application.properties 의 max-file-size)을 넘은 경우: 413
   @ExceptionHandler(MaxUploadSizeExceededException.class)
   private ModelAndView handleMaxUploadSize(Exception e) {
     ModelAndView modelAndView = new ModelAndView();
     modelAndView.addObject("errorTitle", msg("error.fileTooLarge"));
     modelAndView.addObject("exception", msg("error.fileTooLarge.detail"));
     modelAndView.setViewName("errorCommon");
     modelAndView.setStatus(HttpStatus.valueOf(413));
     return modelAndView;
   }

   // CSRF 필터가 폼에서 _csrf 값을 먼저 읽을 때 크기 초과가 발견되면 스프링 예외가 아니라
   // 톰캣 예외(InvalidParameterException ← SizeLimitExceededException)로 오므로 원인을 따라가 확인
   private boolean isUploadTooLarge(Throwable e) {
     for (Throwable t = e; t != null; t = t.getCause()) {
       if (t instanceof MaxUploadSizeExceededException
           || t.getClass().getSimpleName().endsWith("SizeLimitExceededException"))
         return true;
     }
     return false;
   }

   @ExceptionHandler(RuntimeException.class)
   private ModelAndView handleErrorCommon(Exception e) {
     if (isUploadTooLarge(e))
       return handleMaxUploadSize(e);
     ModelAndView modelAndView = new ModelAndView();
     // 제목과 응답 코드는 예외 종류에 맞게(이전에는 모든 오류가 200 으로 응답)
     if (e instanceof CategoryException) {                       // 없는 도서 분야: 기존 문구 유지
       modelAndView.addObject("errorTitle", msg("error.category.title"));
       modelAndView.setStatus(HttpStatus.NOT_FOUND);
     } else if (e instanceof java.util.NoSuchElementException || e instanceof BookIdException) {
       modelAndView.addObject("errorTitle", msg("error.notFound"));   // 없는 게시글·주문·도서
       modelAndView.setStatus(HttpStatus.NOT_FOUND);
     } else if (e instanceof IllegalArgumentException || e instanceof IllegalStateException) {
       modelAndView.addObject("errorTitle", msg("error.common"));   // 잘못된 요청(예: 주문된 도서 삭제)
       modelAndView.setStatus(HttpStatus.BAD_REQUEST);
     } else {
       modelAndView.addObject("errorTitle", msg("error.common"));   // 그 밖의 서버 오류
       modelAndView.setStatus(HttpStatus.INTERNAL_SERVER_ERROR);
     }
     // 메시지가 있으면 메시지만, 없으면 예외 정보 표시
     modelAndView.addObject("exception", e.getMessage() != null ? msg(e.getMessage()) : e.toString());
     modelAndView.setViewName("errorCommon");
     return modelAndView;
   }
}
