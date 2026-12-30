/*
 * 최근 본 도서: 도서 상세 화면을 열 때마다 브라우저(localStorage)에 기억하고
 * 메인 화면·도서 상세 화면에 작은 카드로 보여줌(서버·DB 는 쓰지 않음)
 *   RecentBooks.add({id, name, author, price, image})  - book.html 에서 호출
 *   RecentBooks.render(sectionId, excludeId)           - 섹션 안의 .recent-list 에 카드를 그림(없으면 섹션 숨김)
 * 글자는 모두 textContent 로 넣어 HTML 로 해석되지 않게 함
 */
var RecentBooks = (function () {
	var KEY = 'bookmarket.recentBooks';
	var MAX = 8;   // 최대 8권까지 기억(가장 최근 것이 앞)

	function load() {
		try {
			var list = JSON.parse(localStorage.getItem(KEY) || '[]');
			return Array.isArray(list) ? list : [];
		} catch (e) {
			return [];   // 저장값이 깨졌거나 localStorage 를 쓸 수 없는 경우
		}
	}

	function save(list) {
		try { localStorage.setItem(KEY, JSON.stringify(list)); } catch (e) { /* 저장 불가(사생활 보호 모드 등)면 무시 */ }
	}

	function add(book) {
		if (!book || !book.id) return;
		var list = load().filter(function (b) { return b && b.id !== book.id; });   // 이미 있으면 빼고
		list.unshift(book);                                                       // 맨 앞에 추가
		save(list.slice(0, MAX));
	}

	function el(tag, className, text) {
		var e = document.createElement(tag);
		if (className) e.className = className;
		if (text != null) e.textContent = text;
		return e;
	}

	function render(sectionId, excludeId) {
		var section = document.getElementById(sectionId);
		if (!section) return;
		var box = section.querySelector('.recent-list');
		var list = load().filter(function (b) { return b && b.id && b.id !== excludeId; });
		box.textContent = '';
		if (list.length === 0) { section.classList.add('d-none'); return; }

		var base = window.CONTEXT_PATH || '/BookMarket/';
		list.forEach(function (b) {
			var a = el('a', 'recent-card');
			a.href = base + 'books/book?id=' + encodeURIComponent(b.id);

			var cover = el('div', 'recent-cover');
			// 이미지 주소는 이 사이트의 /images/ 경로만 사용
			if (b.image && String(b.image).indexOf(base + 'images/') === 0) {
				var img = el('img');
				img.src = b.image;
				img.alt = b.name || '';
				img.loading = 'lazy';
				cover.appendChild(img);
			} else {
				cover.appendChild(el('span', 'small text-body-secondary', 'No Image'));
			}
			a.appendChild(cover);
			a.appendChild(el('span', 'recent-name', b.name || b.id));
			if (b.price) a.appendChild(el('span', 'recent-price', b.price));
			box.appendChild(a);
		});
		section.classList.remove('d-none');
	}

	return { add: add, render: render };
})();
