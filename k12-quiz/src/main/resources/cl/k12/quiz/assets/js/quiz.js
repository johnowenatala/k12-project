/**
 * Módulo Quiz
 * 
 * Genera una API para usar desde fuera, lo cual incluye "exportar"
 * un inicializador de Tapestry para realizar todas las tareas de 
 * setup de una quiz
 */
var K12 = (function(pm, $, T){
	
	var m = pm.Quiz = pm.Quiz || {};
	
	var	SELECTED_CHOICE_CSSC = "checkedAnswer",
		PAGE_HOLDER_ID = "quizPageHolder",
		LEAVE_OUT_BUTTON_SEL = 'a.leaveOut',
		PAGE_DIV_SEL_PFX = "#quizPage_",
		WINDOW_SIZE = 3,
		EDIT_QUESTION_CSSC = "editItem",
		ADD_CONTENT_ID = "quizAddContent",
		CONTENTS_ZONE_ID = "contentsZone",
		ENTER_KEY = 13;
	
	var	paginations,
		paginationWindows,
		currentPage = 1,
		currentPageDiv,
		totalPages = 1,
		container,
		localStartDate,
		minutesToComplete;
	
	
	

	/* ********** Manejo de alternativas ************ */
	function clearAlternatives(containerList, clearChecked) {
		var listItems = $(containerList).children("li." + SELECTED_CHOICE_CSSC).removeClass(SELECTED_CHOICE_CSSC);
		if (clearChecked) {
			listItems.find(":checked").attr("checked", false);
		}
	}
	
	function changeLeaveOutButton(button, disabled) {
		$(button).attr("disabled", disabled).toggleClass('active', !disabled);
	}

	/* *************** Paginación *************** */
	
	/**
	 * Inicializa el sistema de paginación
	 */
	function initPagination() {
		totalPages = container.find("div.quizPage").length;
		paginations = container.find("div.pagination");
		paginationWindows = paginations.find("span.pagesWindow");
		paginations.delegate('a', 'click', function(){
			var nextPage = decodePage(this);
			if (nextPage) {
				goToPage(nextPage);
			}
		});
		buildPagination();
	}

	function buildPagination() {
		var pagesFrom = currentPage - WINDOW_SIZE,
			leftOverPages = pagesFrom < 1 ? 1 - pagesFrom : 0,
			pagesTo = currentPage + WINDOW_SIZE,
			rightOverPages = pagesTo > totalPages ? pagesTo - totalPages : 0;

		pagesFrom += leftOverPages;
		pagesTo -= rightOverPages;
		
		if(leftOverPages == 0 || rightOverPages == 0) {
			if(leftOverPages > 0) {
				pagesTo = Math.min(totalPages, pagesTo + leftOverPages);
			} else if(rightOverPages > 0) {
				pagesFrom = Math.max(1, pagesFrom - rightOverPages);
			}
		}

		paginationWindows.empty();
		var i,
			page;
		for(i = pagesFrom; i <= pagesTo; i++) {
			if(i == currentPage) {
				page = $(document.createElement("span")).addClass("current");
			} else {
				page = $(document.createElement("a")).addClass("page").attr("href", "javascript:void(0)");
			}
			page.attr("title", i).html(i).appendTo(paginationWindows);
		}
	}

	function decodePage(anchor) {
		switch(anchor.className) {
		case "page":
			return parseInt(anchor.title);
		case "next":
			if(currentPage < totalPages) {
				return currentPage + 1;
			}
			break;
		case "previous":
			if(currentPage > 1) {
				return currentPage - 1;
			}
			break;
		case "first":
			if(currentPage != 1) {
				return 1;
			}
			break;
		case "last":
			if(currentPage != totalPages) {
				return totalPages;
			}
			break;
		default:
			return null;
		}
	}

	function goToPage(page) {
		var nextPageDiv = container.find(PAGE_DIV_SEL_PFX + page);
		if (nextPageDiv.length) {
			$(currentPageDiv).hide();
			currentPage = page;
			currentPageDiv = nextPageDiv.show();
		}
		buildPagination();
	}

	/* *************** Manejo de tiempo *************** */
	
	function minutesUsed() {
		return Math.ceil(((new Date().getTime()) - localStartDate) / 60000);
	}
	
	function initializeTimer() {
		if (!minutesToComplete) {
			return;
		}
		
		var timer = $("#quizTimer"),
			minutesContainer = $("#timeRemainingContainer"),
			timeRemainingDiv = $("#timeRemaining"),
			warningShowed = false;
		
		if (!timer) {
			return;
		}
		
		var UPDATE_INTERVAL = 30000;
		
		var timerToHideWidth = timeRemainingDiv.width(),
			visible = true;
		function show() {
			timeRemainingDiv.show().animate({width: timerToHideWidth});
			visible = true;
		}
		
		function hide() {
			// el ancho DEBE llegar hasta 1 pues hasta 0 produce errores en !FF
			timeRemainingDiv.animate({width: 1}, null, null, function(){$(this).hide();});
			visible = false;
		}
		
		function toggle() {
			if (visible) {
				hide();
			} else {
				show();
			}
		}
		
		var hiderTimer = window.setTimeout(hide, 7000);
		
		timer.click(function(){
			window.clearTimeout(hiderTimer);
			toggle();
		});
		
		function updateRemainingTime() {
			var minsUsed = minutesUsed(); 
			var minutesRemaining = minutesToComplete - minsUsed;
			minutesRemaining = minutesRemaining < 0 ? 0 : minutesRemaining;
			minutesContainer.html(minutesRemaining);
			if (minutesRemaining <= 5 && !warningShowed) {
				warningShowed = true;
				timeRemainingDiv.addClass("timeWarning");
				if (!visible) {
					show();
				}
			}
		}
		
		// actualizamos cada 30 segundos el timer
		updateRemainingTime();
		window.setInterval(updateRemainingTime, UPDATE_INTERVAL);
		
		
		timer.show();
	}

	/* ********** Inicialización *********** */
	function initializeQuiz(specs) {
		container = $("#" + specs.elementId);
		if (container.length) {
			// lo movemos al body para que sea absoluto respecto al borde superior
			container.appendTo(document.body);
			
			$("#" + PAGE_HOLDER_ID).delegate('div.answerList input', 'click', function() {
					var alternative = $(this).closest('li');
					var altsContainer = alternative.closest('ol');
					clearAlternatives(altsContainer);
					alternative.addClass(SELECTED_CHOICE_CSSC);
					changeLeaveOutButton(altsContainer.next(LEAVE_OUT_BUTTON_SEL), false);
			}).delegate('a.leaveOut', 'click', function() {
				clearAlternatives($(this).prev('ol'), true);
				changeLeaveOutButton(this, true);
			});
			
			initPagination();
	
			goToPage(1);
			
			localStartDate = specs.startDate - (specs.currentTime - new Date().getTime());
			minutesToComplete = specs.minutesToComplete;
			
			$(document).scrollTop(0);
			pm.Modal.show(specs.elementId, "SlideDown", function(){
				initializeTimer();
			});
		}
	}
	
	/**
	 * Un init Tapestry para takeQuiz
	 */
	T.Initializer.takeQuiz = function(specs) {
		initializeQuiz(specs);
	};
	
	/* usa %Prototype% */
	m.cancelCreateQuestion = function(event) {
		var question = event.findElement("li.quizItem");
		T.remove(question);
	};

	m.toggleEditQuestion = function(itemId, edit) {
		$(itemId).toggleClass(EDIT_QUESTION_CSSC, edit);
	};
	
	m.toggleFinishing = function(showOrHide) {
		if (showOrHide) {
			$("#answeredQuestions").html($("#quizPageHolder").find(":checked").length);
			$("#minutesUsed").html(minutesUsed());
		}
		$("#finishTakingQuizButton").toggle(!showOrHide);
		$("#finishingQuizWarning").toggle(showOrHide);
		if (showOrHide) {
			$(window).scrollTop($("#finishingQuizWarning").position().top);
		}
	};
	
	m.initContentsSelector = function(requestURL) {
		var button = $("#" + ADD_CONTENT_ID);
		var input = button.parent().find("input");
		input.keypress(function(event) {
			if (event.which == ENTER_KEY) {
				button.click();
				event.preventDefault();
			}
		});
		button.click(function(){
			var contentDescription;
			if (contentDescription = input.val()) {
				$.post(requestURL, {"contentDescription" : contentDescription}, function(data) {
					T.findZoneManagerForZone(CONTENTS_ZONE_ID).processReply(data);
					input.val("");
					input.focus();
				});
			}
		});
	};
	
	return pm;
	
}(K12 || {}, jQuery, Tapestry));
