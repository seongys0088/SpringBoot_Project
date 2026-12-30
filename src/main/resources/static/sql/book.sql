USE BOOKMARKETDB;

CREATE TABLE IF NOT EXISTS book(
	b_bookId VARCHAR(10) NOT NULL,
	b_name VARCHAR(50),
	b_unitPrice  INTEGER,
	b_author VARCHAR(50),
	b_description TEXT,
	b_publisher VARCHAR(20),
	b_category VARCHAR(20),
	b_unitsInStock LONG,	
	b_releaseDate VARCHAR(20),
	b_condition VARCHAR(20),
	b_fileName  VARCHAR(255),
	PRIMARY KEY (b_bookId)
)DEFAULT CHARSET=utf8mb4;   -- utf8(=utf8mb3)는 이모지 등 4바이트 문자를 저장하지 못하므로 utf8mb4 사용

DELETE FROM book;
INSERT INTO book VALUES('ISBN1234', '자바스크립트 입문', 30000,'조현영', '자바스크립트의 기초부터 심화까지 핵심 문법을 학습한 후 12가지 프로그램을 만들며 학습한 내용을 확인할 수 있습니다. 문법 학습과 실습이 적절히 섞여 있어 프로그램을 만드는 방법을 재미있게 익힐 수 있습니다.','길벗','IT전문서', 1000,'2024/02/20','new','ISBN1234.jpg');
INSERT INTO book VALUES('ISBN1235', '파이썬의 정석', 29800, '조용주,임좌상', '4차 산업혁명의 핵심인 머신러닝, 사물 인터넷(IoT), 데이터 분석 등 다양한 분야에 활용되는 직관적이고 간결한 문법의 파이썬 프로그래밍 언어를 최신 트렌드에 맞게 예제 중심으로 학습할 수 있습니다.','길벗','IT교육교재',1000, '2023/01/10','new', 'ISBN1235.jpg'); 
INSERT INTO book VALUES('ISBN1236', '안드로이드 프로그래밍', 25000, '송미영', '안드로이드의 기본 개념을 체계적으로 익히고, 이를 실습 예제를 통해 익힙니다. 기본 개념과 사용법을 스스로 실전에 적용하는 방법을 학습한 다음 실습 예제와 응용 예제를 통해 실전 프로젝트 응용력을 키웁니다.', '길벗', 'IT교육교재', 1000, '2023/06/30', 'new','ISBN1236.jpg');
INSERT INTO book VALUES('ISBN1237', '유니티 교과서', 32000, '기타무라 마나미', '그림으로 이해하고 만들면서 익히는 유니티 입문서입니다. 556개의 그림으로 유니티 기초를 배우고, 6개의 게임을 직접 만들며 게임 제작 흐름을 익힐 수 있습니다.', '길벗', 'IT교육교재', 1000, '2023/03/15', 'new', 'ISBN1237.jpg');
INSERT INTO book VALUES('ISBN1238', '스프링 부트 웹 프로그래밍', 33000, '김민준', '스프링 부트로 웹 애플리케이션을 만드는 과정을 단계별로 설명합니다. 컨트롤러, 타임리프, JPA, 스프링 시큐리티까지 실습 프로젝트로 익힐 수 있습니다.', '한빛미디어', 'IT전문서', 500, '2024/05/10', 'new', 'ISBN1238.png');
INSERT INTO book VALUES('ISBN1239', '데이터베이스와 SQL 기초', 27000, '이서연', '관계형 데이터베이스의 개념과 SQL 문법을 예제 중심으로 학습합니다. MySQL을 사용해 테이블 설계부터 조인, 서브쿼리, 트랜잭션까지 다룹니다.', '이지스퍼블리싱', 'IT교육교재', 800, '2023/09/01', 'new', 'ISBN1239.png');
INSERT INTO book VALUES('ISBN1241', 'HTML5+CSS3 웹 표준 입문', 24000, '박지훈', '웹 페이지 제작의 기본인 HTML5와 CSS3를 처음부터 차근차근 배웁니다. 반응형 웹과 플렉스박스, 그리드 레이아웃까지 실습으로 익힙니다.', '길벗', 'IT교육교재', 1200, '2022/11/20', 'old', 'ISBN1241.png');
INSERT INTO book VALUES('ISBN1242', '자료구조와 알고리즘 입문', 29000, '최유진', '자바로 배우는 자료구조와 알고리즘 입문서입니다. 배열, 스택, 큐, 트리, 그래프와 정렬·탐색 알고리즘을 그림과 코드로 쉽게 설명합니다.', '한빛미디어', 'IT전문서', 600, '2024/01/25', 'E-Book', 'ISBN1242.png');

