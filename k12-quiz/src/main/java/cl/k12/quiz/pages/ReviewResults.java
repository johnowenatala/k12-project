/**
 * $Id: ReviewResults.java 3233 2011-10-28 17:30:30Z john $
 */
package cl.k12.quiz.pages;

import java.io.IOException;
import java.io.OutputStream;
import java.text.Format;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import javax.mail.MessagingException;

import org.apache.commons.lang.StringEscapeUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.ClientAnchor;
import org.apache.poi.ss.usermodel.Comment;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Drawing;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Hyperlink;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.RichTextString;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.tapestry5.Link;
import org.apache.tapestry5.ValueEncoder;
import org.apache.tapestry5.annotations.Cached;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectComponent;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.corelib.components.Zone;
import org.apache.tapestry5.func.F;
import org.apache.tapestry5.func.Mapper;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.PageRenderLinkSource;
import org.apache.tapestry5.services.Request;
import org.apache.tapestry5.services.Response;

import cl.k12.core.exceptions.AccessToResourceNotAllowedException;
import cl.k12.core.exceptions.ActionCheckFailureException;
import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.exceptions.ResourceException;
import cl.k12.core.exceptions.UnhandleableException;
import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.ResourceVersion;
import cl.k12.core.resultprocessors.RenderDecorator;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.FeedbackMessagesSupport;
import cl.k12.core.services.ResourceManager;
import cl.k12.core.util.EventReturnConstants;
import cl.k12.core.util.FormatUtils;
import cl.k12.core.util.SafeCast;
import cl.k12.quiz.dao.QuizResultDAO;
import cl.k12.quiz.dao.impl.QuizResultHibernateDAO;
import cl.k12.quiz.model.PrintableQuestionResult;
import cl.k12.quiz.model.PrintableResult;
import cl.k12.quiz.model.QuizStatus;
import cl.k12.quiz.model.entities.Answer;
import cl.k12.quiz.model.entities.AnswerChoice;
import cl.k12.quiz.model.entities.Content;
import cl.k12.quiz.model.entities.MultipleChoiceAnswer;
import cl.k12.quiz.model.entities.MultipleChoiceQuestion;
import cl.k12.quiz.model.entities.Question;
import cl.k12.quiz.model.entities.Quiz;
import cl.k12.quiz.model.entities.QuizSection;
import cl.k12.quiz.model.entities.Result;
import cl.k12.quiz.model.entities.Unit;
import cl.k12.quiz.services.QuizManager;

/**
 * @author john
 *
 */
@Import(stylesheet= {"${quiz.css}/quiz.css"}, library= {"${quiz.js}/quiz.js"})
public class ReviewResults {

	public static final String JUST_PUBLISHED_ARG = "1";

	private static final String QUIZ_REVIEW_ANSWERS_ID = "quizReviewAnswers";
	
	private static ValueEncoder<Integer> demandLevelsPrinter = new ValueEncoder<Integer>() {
		@Override
		public String toClient(Integer value) {
			return value.toString()+"%";
		}
		@Override
		public Integer toValue(String clientValue) {
			return null;
		}
	};
	
	private static Mapper<Result, PrintableResult> printableResultMapper = new Mapper<Result, PrintableResult>() {
		public PrintableResult map(Result value) {
			return new PrintableResult(value);
		};
	};
	
	private static Comparator<PrintableResult> printableResultComparator = new Comparator<PrintableResult>() {
	
		@Override
		public int compare(PrintableResult o1, PrintableResult o2) {
			String o1FullName = o1.getFullname();
			String o2FullName = o2.getFullname();
			if (o1FullName == null) {
				o1FullName = "";
			}
			if (o2FullName == null) {
				o2FullName = "";
			}
			return String.CASE_INSENSITIVE_ORDER.compare(o1FullName, o2FullName);
		}
	};

	private static Comparator<Unit> unitOrder = new Comparator<Unit>() {
	
		@Override
		public int compare(Unit o1, Unit o2) {
			if (o1 == o2) return 0;
			if (o2 == null) return 1;
			if (o1 == null) return -1;
			int id1 = o1.getId();
			int id2 = o2.getId();
			if (id1 == id2)	return 0;
			if (id2 == 0) return 1;
			if (id1 == 0) return -1;
			return id1 - id2;
		}
	};

	@Inject
	private ResourceManager resourceManager;
	
	@Inject
	private Request request;

	@Inject
	private AccessControlManager accessControlManager;

	@Inject
	private DAOFactory daoFactory;
	
	@Inject
	private Messages messages;
	
	@Inject
	private QuizManager quizManager;
	
	@Inject
	private PageRenderLinkSource pageRenderLinkSource;
	
	@Inject
	private Response response;
	
	@Environmental
	private FeedbackMessagesSupport feedbackMessagesSupport;
	
	@InjectComponent
	private Zone quizReviewAnswers;
	
	@InjectComponent("updateQuizResultsForm")
	private Form updateQuizResultsForm;
	
	@InjectComponent
	private Zone quizZone;

	@InjectComponent
	private Zone quizReviewAnswersByQuestion;
	
	@Property
	private Quiz quiz;
	
	@Property
	private PrintableResult printableResult;
	
	@SuppressWarnings("unused")
	@Property
	private PrintableQuestionResult printableQuestionResult;
	
	private boolean justPublished = false;

	private byte originalMinimumQualification;

	private byte originalMaximumScore;

	private byte originalDemandLevel;

	private Format dateFormat;

	private QuizResultDAO quizResultDAO;

	private Map<Unit,List<PrintableQuestionResult>> quizResultsByQuestion;

	private Unit selectedUnit;

	void onActivate(long quizId, String justPublished) {
		if (JUST_PUBLISHED_ARG.equals(justPublished)) {
			this.justPublished = true;
		}
	}
	
	Object onActivate(long quizId) throws DatabaseException, UnhandleableException, AccessToResourceNotAllowedException, ResourceException {
		quiz = (Quiz) resourceManager.get(quizId, ResourceVersion.NEXT);
		if (quiz.getStatus() != QuizStatus.OPEN && quiz.getStatus() != QuizStatus.CLOSED) {
			return pageRenderLinkSource.createPageRenderLinkWithContext(EditQuiz.class, quiz.getId());
		}
		try {
			accessControlManager.check(CoreAction.EDIT_RESOURCE.toAction(), quiz);
		} catch (ActionCheckFailureException e) {
			throw new AccessToResourceNotAllowedException(e.getMessage(), e);
		}
		//En muchas partes asumimos que la prueba tiene exactamente una seccion!
		if (quiz.getSections() == null || quiz.getSections().size() != 1) {
			throw new ResourceException("Error Q-QS-228. Favor informar cuanto antes a ayuda@k12.cl / please inform as soon as posible to ayuda@k12.cl ");
		}
		return EventReturnConstants.BREAK;
	}
	
	Object onActivate() throws ResourceException {
		throw new ResourceException(messages.get("noQuiz"));
	}

	Object onPassivate() {
		if (quiz != null) {
			return quiz.getId();
		} else {
			return null;
		}
	}
	
	
	void onActionFromDownloadSpreadsheet() {
		try {
			long now = System.currentTimeMillis();
			Workbook workbook = getAsWorkSheet(now);
			printWorkbook(workbook, now);
		} catch (RuntimeException e) {
			throw e;
		} catch (Exception e) {
			throw new RuntimeException(e.getMessage(),e);
		}
	}

	void onActionFromDownloadSpreadsheetByQuestion() {
		try {
			long now = System.currentTimeMillis();
			Workbook workbook = getAsWorkSheetByQuestion(now);
			printWorkbook(workbook, now);
		} catch (RuntimeException e) {
			throw e;
		} catch (Exception e) {
			throw new RuntimeException(e.getMessage(),e);
		}
	}

	void onPrepareForSubmitFromUpdateQuizResultsForm() {
		originalMinimumQualification = quiz.getMinimumQualification();
		originalMaximumScore = quiz.getMaximumScore();
		originalDemandLevel = quiz.getDemandLevel();
	}
	
	void onValidateFromUpdateQuizResultsForm() {
		if (originalMinimumQualification == quiz.getMinimumQualification() &&
				originalMaximumScore == quiz.getMaximumScore() &&
				originalDemandLevel == quiz.getDemandLevel()
				) {
			//No hubo cambios, asi que lo haremos fallar
			updateQuizResultsForm.recordError("no changes");
		}
	}
	
	Object onFailureFromUpdateQuizResultsForm() {
		return new RenderDecorator().info(messages.get("no-changes"));
	}
	
	Object onSuccessFromUpdateQuizResultsForm() {
		try {
			quizManager.updateAllScoresFor(quiz);
			daoFactory.commit();
			return new RenderDecorator(quizReviewAnswers.getBody()).success(messages.get("changes-success"));
		} catch (Exception e) {
			return new RenderDecorator().error(messages.format("changes-fail",e.getLocalizedMessage()));
		}
	}
	
	Object onValueChangedFromSelectQuestionsUnit() {
		return quizReviewAnswersByQuestion.getBody();
	}
	
	@CommitAfter
	Object onActionFromOpenCloseQuiz() {
		quiz.setStatus(QuizStatus.OPEN.equals(quiz.getStatus()) ? QuizStatus.CLOSED : QuizStatus.OPEN);
		if (request.isXHR()) {
			return quizZone.getBody();
		} else {
			return null;
		}
	}
	
	Object onActionFromSendResults() {
		List<Result> results = getResultDAO().findFor(quiz);
		for (Result result : results) {
			try {
				quizManager.sendResult(result);
			} catch (MessagingException e) {
			}
		}
		return new RenderDecorator().success("Se han enviado los resultados");
	}

	void afterRender() {
		if (justPublished) {
			feedbackMessagesSupport.success(messages.get("quizPublished"));
		}
	}

	/**
	 * @return the quizZoneId
	 */
	public String getQuizReviewAnswersId() {
		return QUIZ_REVIEW_ANSWERS_ID;
	}

	public String getFinishDate() {
		if (dateFormat == null) {
			dateFormat = FormatUtils.getDateTimeFormat();
		}
		return dateFormat.format(printableResult.getFinishDate());
	}
	public String getFinishDateTooltip() {
		return messages.format("finishDate-tooltip", printableResult.getTime());
	}
	public String getTimeExceded() {
		int excess = quiz.getMinutesToComplete() == null ? 0 :  printableResult.getTime() - quiz.getMinutesToComplete();
		if (excess > 0) {
			return messages.format("finishDate-timeExceded", excess);
		}
		return null;
	}
	
	public Object[] getResultDetailsContext() {
		return new Object[] {printableResult.getResult(), quizManager.computeUniqueCode(printableResult.getResult()) };
//		return Arrays.asList(printableResult.getResult(), quizManager.computeUniqueCode(printableResult.getResult()) );
	}
	
	public Format getDecimalFormat() {
		return FormatUtils.getSimpleDecimalFormat();
	}
	
	@Cached
	public List<PrintableResult> getQuizResults() {
		return F.flow(getResultDAO().findFor(quiz)).map(printableResultMapper).sort(printableResultComparator).toList();
	}

	@Cached
	public List<Integer> getDemandLevels() {
		return Arrays.asList(Quiz.DEMAND_LEVELS_AVAILABLE);
	}
	
	public ValueEncoder<Integer> getDemandLevelsPrinter() {
		return demandLevelsPrinter;
	}
	
	public List<PrintableQuestionResult> getQuizResultsByQuestion() {
		return getQuizResultsByQuestion(getSelectedUnit());
	}

	@SuppressWarnings("rawtypes")
	public List<PrintableQuestionResult> getQuizResultsByQuestion(Unit filterUnit) {
		if (quizResultsByQuestion == null) {
			quizResultsByQuestion = new TreeMap<Unit, List<PrintableQuestionResult>>(unitOrder);
		}
		if (!quizResultsByQuestion.containsKey(filterUnit)) {
//			try {
//				Thread.sleep(3000);
//			} catch (InterruptedException e) {
//			}
			List<Result> results = getResultDAO().findFor(quiz);
//			List<PrintableQuestionResult> questionResults = new ArrayList<PrintableQuestionResult>();
			List<PrintableQuestionResult> questionResults = null;
			Question question;
			Answer<?> answer;
			List<Answer<?>> answers;
			Unit lastCurrentUnit = null;;
			Unit currentUnit = null;
			
			int questionIndex = 0;
			
			for (QuizSection section : quiz.getSections()) {
				for (Iterator iterator = section.getQuestions().iterator(); iterator.hasNext();) {
					answers = new ArrayList<Answer<?>>();
					question = (Question) iterator.next();
					questionIndex++;
					/*
					 * esto es para eliminar el filtro por unidad
					lastCurrentUnit = currentUnit;
					currentUnit = question.getContent().getUnit();
					if (filterUnit != null && !currentUnit.equals(filterUnit)) {
						continue;
					}
					*/
					int correctAnswers = 0;
					int incorrectResponses = 0;
					int unanswered = 0;
					
					for (Result result : results) {
						answer = result.getQuestionResults().get(question);
						answers.add(answer);
						Float qua = answer.getQualification();
						if (qua == null || qua < 0) {
							unanswered++;
						} else if (qua >= 0.99) {
							correctAnswers++;
						} else {
							incorrectResponses++;
						}
					}
					
					if (questionResults == null || currentUnit != lastCurrentUnit) {
						questionResults = quizResultsByQuestion.get(currentUnit);
						
						if (questionResults == null) {
							quizResultsByQuestion.put(currentUnit, new ArrayList<PrintableQuestionResult>());
							questionResults = quizResultsByQuestion.get(currentUnit);
						}
					}
					questionResults.add(new PrintableQuestionResult(question, answers, questionIndex, correctAnswers, incorrectResponses, unanswered));
				}
			}
			quizResultsByQuestion.put(filterUnit,questionResults);
		}
		return quizResultsByQuestion.get(filterUnit);
	}
	
	public Unit getSelectedUnit() {
		/*
		 * esto es para eliminar el filtro por unidad
		if (selectedUnit == null) {
			getQuizUnits();
		}
		return selectedUnit;
		*/
		return null;
	}
	
	public void setSelectedUnit(Unit selectedUnit) {
		this.selectedUnit = selectedUnit;
	}
	
	@Cached
	public Map<Unit,String> getQuizUnits() {
		Map<Unit,String> quizUnits = new TreeMap<Unit, String>(unitOrder);
		for (Content content : quiz.getContents()) {
			Unit unit = content.getUnit();
			if (unit == null) {
				continue;
			}
			if (selectedUnit == null) {
				selectedUnit = unit;
			}
			if (!quizUnits.containsKey(unit)) {
				
				quizUnits.put(unit, unit.getName());
			}
		}
		return quizUnits;
	}
	
	public String getOpenCloseButtonTitle() {
		if (QuizStatus.OPEN.equals(quiz.getStatus())) {
			return messages.get("closeQuizButton-title");
		} else {
			return messages.get("openQuizButton-title");
		}
	}
	
	public String getOpenCloseButtonText() {
		if (QuizStatus.OPEN.equals(quiz.getStatus())) {
			return messages.get("closeQuizButton-text");
		} else {
			return messages.get("openQuizButton-text");
		}
	}
	
	public String getOpenCloseButtonClass() {
		if (QuizStatus.OPEN.equals(quiz.getStatus())) {
			return "cancel";
		} else {
			return "redoQuiz";
		}
	}
	
	private QuizResultDAO getResultDAO() {
		if (quizResultDAO == null) {
			quizResultDAO = daoFactory.getGenericDAO(QuizResultHibernateDAO.class);
		}
		return quizResultDAO;
	}

	private Workbook getAsWorkSheet(long now) {
		XSSFWorkbook workbook = new XSSFWorkbook();
		XSSFSheet sheet = workbook.createSheet(messages.get("spreedsheet-sheet-name"));
		
		Font font;
		
		CreationHelper helper = workbook.getCreationHelper();
		
		CellStyle dateStyle = workbook.createCellStyle();
		dateStyle.setDataFormat(helper.createDataFormat().getFormat(FormatUtils.DATE_TIME));//"DD/MM/AAAA HH:MM"));
		CellStyle decimalStyle = workbook.createCellStyle();
		decimalStyle.setDataFormat(helper.createDataFormat().getFormat(FormatUtils.SIMPLE_DECIMAL));//"0.0"));
		
		font = workbook.createFont();
		font.setColor(IndexedColors.DARK_BLUE.getIndex());
		font.setFontName("Arial");
		font.setFontHeightInPoints((short)10);
		CellStyle qualificationApprovedStyle = workbook.createCellStyle();
		qualificationApprovedStyle.setDataFormat(helper.createDataFormat().getFormat(FormatUtils.SIMPLE_DECIMAL));//"0.0"));
		qualificationApprovedStyle.setFont(font);
		font = null;
		
		font = workbook.createFont();
		font.setColor(IndexedColors.RED.getIndex());
		font.setFontName("Arial");
		font.setFontHeightInPoints((short)10);
		CellStyle qualificationFailedStyle = workbook.createCellStyle();
		qualificationFailedStyle.setDataFormat(helper.createDataFormat().getFormat(FormatUtils.SIMPLE_DECIMAL));//"0.0"));
		qualificationFailedStyle.setFont(font);
		font = null;
		
		CellStyle headerStyle = workbook.createCellStyle();
		headerStyle.setDataFormat(helper.createDataFormat().getFormat("TEXT"));
		headerStyle.setBorderBottom(CellStyle.BORDER_THIN);
		headerStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
		headerStyle.setFillPattern(CellStyle.SOLID_FOREGROUND);
		
		CellStyle timeExcededStyle = workbook.createCellStyle();
		timeExcededStyle.setFillForegroundColor(IndexedColors.ROSE.getIndex());
		timeExcededStyle.setFillPattern(CellStyle.SOLID_FOREGROUND);
		
		font = workbook.createFont();
		font.setColor(IndexedColors.RED.getIndex());
		font.setFontName("Arial");
		font.setFontHeightInPoints((short)10);
		CellStyle errorCellStyle = workbook.createCellStyle();
		errorCellStyle.setFont(font);
		
		int rowCount = 0;
		int colCount = 0;
		Row row;
		Cell cell;
		CreationHelper factory = workbook.getCreationHelper();
		Drawing drawing = sheet.createDrawingPatriarch();
		
		/*
		 * Primero un pequeño encabezado.
		 */
		Link link = pageRenderLinkSource.createPageRenderLinkWithContext(getClass(), onPassivate());
		String stringLink = link.toAbsoluteURI();
		row = sheet.createRow(rowCount++);
		colCount = 0;
		row.createCell(colCount++).setCellValue(messages.get("spreedsheet-quiz-title"));
		row.createCell(colCount++).setCellValue(quiz.getTitle());
		
		row = sheet.createRow(rowCount++);
		colCount = 0;
		row.createCell(colCount++).setCellValue(messages.get("spreedsheet-url-title"));
		
		Hyperlink hyperlink = helper.createHyperlink(Hyperlink.LINK_URL);
		hyperlink.setAddress(stringLink);
		cell = row.createCell(colCount++); 
		cell.setCellValue(stringLink);
		cell.setHyperlink(hyperlink);
		
		row = sheet.createRow(rowCount++);
		colCount = 0;
		row.createCell(colCount++).setCellValue(messages.get("spreedsheet-date-title"));
		row.createCell(colCount++).setCellValue(FormatUtils.getDateTimeFormat().format(new Date(now)));
		
		rowCount++;
		
		/*
		 * Los titulos
		 */
		row = sheet.createRow(rowCount++);
		
		colCount = 0;
		sheet.setColumnWidth(colCount, 256*30);
		row.createCell(colCount++).setCellValue(messages.get("fullname-header"));
		sheet.setColumnWidth(colCount, 256*18);
		row.createCell(colCount++).setCellValue(messages.get("finishDate-header"));
		sheet.setColumnWidth(colCount, 256*13);
		row.createCell(colCount++).setCellValue(messages.get("time-header"));
		sheet.setColumnWidth(colCount, 256*11);
		row.createCell(colCount++).setCellValue(messages.get("correctAnswersCount-header"));
		sheet.setColumnWidth(colCount, 256*13);
		row.createCell(colCount++).setCellValue(messages.get("incorrectResponsesCount-header"));
		sheet.setColumnWidth(colCount, 256*10);
		row.createCell(colCount++).setCellValue(messages.get("unansweredQuestionsCount-header"));
		row.createCell(colCount++).setCellValue(messages.get("score-header"));
		row.createCell(colCount++).setCellValue(messages.get("qualification-header"));
		sheet.setColumnWidth(colCount, 256*30);
		row.createCell(colCount++).setCellValue(messages.get("comments-header"));
		
		for (Cell headerCell : row) {
			headerCell.setCellStyle(headerStyle);
		}
		
		/*
		 * Contenido
		 */
		int time;
		int maxTime = quiz.getMinutesToComplete() == null ? 0 : quiz.getMinutesToComplete();
		for (PrintableResult result : getQuizResults()) {
			colCount = 0;
			row = sheet.createRow(rowCount++);
			row.createCell(colCount++).setCellValue(result.getFullname());
			cell = row.createCell(colCount++);
			cell.setCellValue(result.getFinishDate());
			cell.setCellStyle(dateStyle);
			
			cell = row.createCell(colCount++);
			time = result.getTime();
			cell.setCellValue(time);
			if (maxTime > 0 && time > maxTime) {
				cell.setCellStyle(timeExcededStyle);
				
				// When the comment box is visible, have it show in a 2x3 space
			    ClientAnchor anchor = factory.createClientAnchor();
			    anchor.setCol1(cell.getColumnIndex());
			    anchor.setCol2(cell.getColumnIndex()+2);
			    anchor.setRow1(row.getRowNum());
			    anchor.setRow2(row.getRowNum()+3);

			    // Create the comment and set the text+author
			    Comment comment = drawing.createCellComment(anchor);
			    RichTextString str = factory.createRichTextString(messages.get("time-exceded"));
			    comment.setString(str);
			    comment.setAuthor("k12");

			    // Assign the comment to the cell
			    cell.setCellComment(comment);
				
			}
			
			row.createCell(colCount++).setCellValue(result.getCorrectAnswersCount());
			row.createCell(colCount++).setCellValue(result.getIncorrectResponsesCount());
			row.createCell(colCount++).setCellValue(result.getUnansweredQuestionsCount());
			
			cell = row.createCell(colCount++);
			cell.setCellValue(result.getScore());
			cell.setCellStyle(decimalStyle);
			
			double qua = result.getQualification();
			cell = row.createCell(colCount++);
			cell.setCellValue(qua);
			if (qua >= 4.0) {
				cell.setCellStyle(qualificationApprovedStyle);
			} else {
				cell.setCellStyle(qualificationFailedStyle);
			}
			
			if (result.getResult().isQuizClosedAtSubmit()) {
				cell = row.createCell(colCount++);
				cell.setCellValue(messages.get("quizClosed"));
				cell.setCellStyle(errorCellStyle);
			}
		}
		return workbook;
	}

	private Workbook getAsWorkSheetByQuestion(long now) {
		XSSFWorkbook workbook = new XSSFWorkbook();
		XSSFSheet sheet = workbook.createSheet(messages.get("spreedsheet-questionssheet-name"));
		
		Drawing drawing = sheet.createDrawingPatriarch();
		
		CreationHelper helper = workbook.getCreationHelper();
		
		XSSFCellStyle headerStyle = workbook.createCellStyle();
		headerStyle.setDataFormat(helper.createDataFormat().getFormat("TEXT"));
		headerStyle.setBorderBottom(CellStyle.BORDER_THIN);
		headerStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
		headerStyle.setFillPattern(CellStyle.SOLID_FOREGROUND);
		
		CellStyle percentStyle = workbook.createCellStyle();
		percentStyle.setDataFormat(helper.createDataFormat().getFormat("0%"));

		CellStyle fullTextStyle = workbook.createCellStyle();
		fullTextStyle.setDataFormat(helper.createDataFormat().getFormat("TEXT"));
		fullTextStyle.setWrapText(true);
		
		XSSFCellStyle unitStyle = workbook.createCellStyle();
		unitStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
		unitStyle.setFillPattern(CellStyle.SOLID_FOREGROUND);
		
		int rowCount = 0;
		int colCount = 0;
		Row row;
		Cell cell;
		
		
		/*
		 * Primero un pequeño encabezado.
		 */
		Link link = pageRenderLinkSource.createPageRenderLinkWithContext(getClass(), onPassivate());
		String stringLink = link.toAbsoluteURI();
		row = sheet.createRow(rowCount++);
		colCount = 0;
		row.createCell(colCount++).setCellValue(messages.get("spreedsheet-quiz-title"));
		row.createCell(colCount++).setCellValue(quiz.getTitle());
		
		row = sheet.createRow(rowCount++);
		colCount = 0;
		row.createCell(colCount++).setCellValue(messages.get("spreedsheet-url-title"));
		
		Hyperlink hyperlink = helper.createHyperlink(Hyperlink.LINK_URL);
		hyperlink.setAddress(stringLink);
		cell = row.createCell(colCount++); 
		cell.setCellValue(stringLink);
		cell.setHyperlink(hyperlink);
		
		row = sheet.createRow(rowCount++);
		colCount = 0;
		row.createCell(colCount++).setCellValue(messages.get("spreedsheet-date-title"));
		row.createCell(colCount++).setCellValue(FormatUtils.getDateTimeFormat().format(new Date(now)));
		
		rowCount++;
		
		/*
		 * Los titulos
		 */
		row = sheet.createRow(rowCount++);
		
		colCount = 0;
		sheet.setColumnWidth(colCount, 256*50);
		row.createCell(colCount++).setCellValue(messages.get("spreedsheet-question-header"));
		sheet.setColumnWidth(colCount, 256*11);
		row.createCell(colCount++).setCellValue(messages.get("correctAnswersCount-header"));
		sheet.setColumnWidth(colCount, 256*13);
		row.createCell(colCount++).setCellValue(messages.get("incorrectResponsesCount-header"));
		sheet.setColumnWidth(colCount, 256*11);
		row.createCell(colCount++).setCellValue(messages.get("unansweredQuestionsCount-header"));
		sheet.setColumnWidth(colCount, 256*10);
		row.createCell(colCount++).setCellValue(messages.get("correctAnswersPercent-header"));
		sheet.setColumnWidth(colCount, 256*13);
		row.createCell(colCount++).setCellValue(messages.get("incorrectResponsesPercent-header"));
		sheet.setColumnWidth(colCount, 256*10);
		row.createCell(colCount++).setCellValue(messages.get("unansweredPercent-header"));
		

		final int alternativesQuantity = quiz.getAlternativesQuantity();
		//la correcta primero

		row.createCell(colCount++).setCellValue("Alt. Correcta");
		for (int i = 1; i < alternativesQuantity; i++) {
			row.createCell(colCount++).setCellValue("Alt. "+(i+1));
		}
		
		for (Cell headerCell : row) {
			headerCell.setCellStyle(headerStyle);
		}
		
		/*
		 * Contenido
		 */
//		Map<Unit, List<PrintableQuestionResult>> quizResultsByQuestion = getQuizResultsByQuestion(null);
		
		Set<Unit> units = getQuizUnits().keySet();
		
		if (units.isEmpty()) {
			units = new HashSet<Unit>();
			units.add(null);
		}
		
		for (Unit unit : units) {
			colCount = 0;
			/*
			 * esto es para eliminar el filtro por unidad
			row = sheet.createRow(rowCount++);
			
			cell = row.createCell(colCount++);
			cell.setCellValue(unit.getName());
			cell.setCellStyle(unitStyle);
			 */
			
			List<PrintableQuestionResult> results = getQuizResultsByQuestion(unit);
			if (results == null || results.isEmpty()) {
				sheet.createRow(rowCount++).createCell(0).setCellValue(messages.get("spreedsheet-unit-empty"));
			} else {
				Question q0;
				MultipleChoiceQuestion q;
				AnswerChoice[] answers;
				int[] answersCount;
				answers = new AnswerChoice[alternativesQuantity];
				answersCount = new int[alternativesQuantity];
				for (PrintableQuestionResult result : results) {
					colCount = 0;
					row = sheet.createRow(rowCount++);
					cell = row.createCell(colCount++);
					cell.setCellValue(result.getQuestionIndex() + ".- " + StringEscapeUtils.unescapeHtml(result.getQuestionText()));
					cell.setCellStyle(fullTextStyle);
					row.createCell(colCount++).setCellValue(result.getCorrectAnswersCount());
					row.createCell(colCount++).setCellValue(result.getIncorrectResponsesCount());
					row.createCell(colCount++).setCellValue(result.getUnansweredCount());
					
					cell = row.createCell(colCount++);
					cell.setCellFormula("B"+rowCount+"/SUM(B"+rowCount+":D"+rowCount+")");
					cell.setCellStyle(percentStyle);
					cell = row.createCell(colCount++);
					cell.setCellFormula("C"+rowCount+"/SUM(B"+rowCount+":D"+rowCount+")");
					cell.setCellStyle(percentStyle);
					cell = row.createCell(colCount++);
					cell.setCellFormula("D"+rowCount+"/SUM(B"+rowCount+":D"+rowCount+")");
					cell.setCellStyle(percentStyle);
					// columnas con respuestas por opcion
					q0 = result.getQuestion();
					q = SafeCast.cast(q0);
					Arrays.fill(answers, null);
					Arrays.fill(answersCount, 0);
					answers[0] = q.getCorrectAnswer();
					int i = 1;
					for (AnswerChoice choice : q.getIncorrectAnswers()) {
						answers[i] = choice;
						i++;
					}
					//tengo las answers, ahora voy a contar
					for (@SuppressWarnings("rawtypes") Answer answer : result.getAnswers()) {
						if (SafeCast.is(answer, MultipleChoiceAnswer.class)) {
							MultipleChoiceAnswer multipleChoiceAnswer = SafeCast.cast(answer);
							AnswerChoice choice = multipleChoiceAnswer.getAnswerChoice();
							for (i = 0; i < answers.length && answers[i] != null; i++) {
								if (answers[i].equals(choice)) {
									answersCount[i]++;
								}
							}
						}
					}
					String optionText;
					ClientAnchor anchor = helper.createClientAnchor();
					Comment comment;
				    anchor.setRow1(rowCount);
				    anchor.setRow2(rowCount+3);
					//y ahora en answersCount tengo el conteo! (uf!)
					for (i = 0; i < answers.length && answers[i] != null; i++) {
						cell = row.createCell(colCount++);
						cell.setCellFormula(answersCount[i]+"/SUM(B"+rowCount+":D"+rowCount+")");
						cell.setCellStyle(percentStyle);
						optionText = answers[i].getText();
						// como un comntario
						anchor.setCol1(colCount);
						anchor.setCol2(colCount+1);
						comment = drawing.createCellComment(anchor);
						comment.setString(helper.createRichTextString(optionText));
						comment.setAuthor("k12");
						cell.setCellComment(comment);
					}
				}
			}
			/*
			 * esto es para eliminar el filtro por unidad
			 * la siguiente linea:
			 */
			break;
		}
		
		return workbook;
	}
		
	private void printWorkbook(Workbook workbook, long now) {
		try {
			response.setHeader("Content-Disposition", "attachment; filename=\""+messages.get("spreedsheet-filename")+".xlsx\"");
			response.setDateHeader("Last-Modified", now);
			OutputStream out = response.getOutputStream("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
			workbook.write(out);
			out.flush();
			out.close();
		} catch (IOException e) {
			throw new RuntimeException(e.getMessage(),e);
		}
	}
	
///////////////////////////////////
	/*
	 * TODO; esto se podria hacer con paginacion real
	 * El problema que tuve, es el reordenamiento.
	 * Particularmente el reorde t:exclude="score"nar por cantidad de preguntas
	 * buenas, malas, omitidas o por el puntaje final (nota).
	 */
//	private GridDataSource quizResultsSource;
//	
//	public GridDataSource getQuizResults() {
//		if (quizResultsSource == null) {
//			quizResultsSource = new GridDataSource() {
//
//				private List<PrintableResult> results;
//				private int startIndex = 0;
//				
//				@Override
//				public int getAvailableRows() {
//					return getResultDAO().countResultsFor(quiz);
//				}
//
//				@Override
//				public void prepare(int startIndex, int endIndex, List<SortConstraint> sortConstraints) {
//					System.out.println("Prepare!:");
//					for (SortConstraint sortConstraint : sortConstraints) {
//						System.out.println("\""+sortConstraint.getPropertyModel().getPropertyName() + "\" : "+sortConstraint.getColumnSort().name());
//					}
//					
//					this.startIndex = startIndex;
//					results = F.flow(getResultDAO().findFor(quiz, startIndex, endIndex)).map(new Mapper<Result, PrintableResult>() {
//							public PrintableResult map(Result value) {
//								return new PrintableResult(value);
//							};
//					}).toList();
//					
//				}
//
//				@Override
//				public Object getRowValue(int index) {
//					return results.get(index - startIndex);
//				}
//
//				@SuppressWarnings("rawtypes")
//				@Override
//				public Class getRowType() {
//					return PrintableResult.class;
//				}
//			};
//		}
//		return quizResultsSource;
//	}
	
}

