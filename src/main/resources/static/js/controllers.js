// 애플리케이션 주소(context path). header 에서 CONTEXT_PATH 로 넘겨줌(없으면 기본값)
function contextPath() { return window.CONTEXT_PATH || "/BookMarket/"; }

function addToCart(bookid)
{
   
   if (confirm(window.MSG ? MSG.cartAdd : "장바구니에 도서를 추가합니까?")==true){
	
		document.addForm.action=contextPath() + "cart/book/"+bookid;			
   		document.addForm.submit();
	
   
   }
   
    
}
function removeFromCart(bookid, cartId) {
	
	   document.removeForm.action = contextPath() + "cart/book/"+bookid;		
	   document.removeForm.submit();	  
	   setTimeout('location.reload()',10); 
	}
function clearCart(cartId) {
	if (confirm(window.MSG ? MSG.cartClear : "모든 도서를 장바구니에서 삭제합니까?")==true){
		
	   document.clearForm.submit();
	   setTimeout('location.reload()',10); 
	
	}
	
}

function deleteConfirm(id){ 
   // 삭제는 CSRF 토큰이 담긴 POST 폼(book.html 의 deleteForm)으로 전송
   if (confirm(window.MSG ? MSG.bookDelete : "삭제 합니다!!") == true) document.deleteForm.submit(); 
   else  return;
} 