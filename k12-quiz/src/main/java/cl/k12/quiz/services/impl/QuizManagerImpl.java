/**
 * $Id: QuizManagerImpl.java 3030 2011-05-10 21:39:47Z john $
 */
package cl.k12.quiz.services.impl;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import javax.mail.MessagingException;

import org.apache.commons.lang.StringEscapeUtils;
import org.apache.tapestry5.Asset;
import org.apache.tapestry5.ioc.Resource;
import org.apache.tapestry5.services.AssetSource;
import org.apache.tapestry5.services.PageRenderLinkSource;
import org.chenillekit.template.services.FreeMarker;
import org.chenillekit.template.services.TemplateService;

import cl.k12.commons.mail.MailAccount;
import cl.k12.commons.mail.SimpleMessage;
import cl.k12.commons.mail.services.EmailService;
import cl.k12.core.model.entities.AnonymousUser;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.HTML2TextParser;
import cl.k12.core.services.LocalizedMessages;
import cl.k12.core.services.SiteLoader;
import cl.k12.core.services.UserSessionStateSource;
import cl.k12.core.services.impl.Messages;
import cl.k12.core.util.Encrypter;
import cl.k12.core.util.FormatUtils;
import cl.k12.core.util.SafeCast;
import cl.k12.quiz.dao.QuestionDAO;
import cl.k12.quiz.dao.QuizResultDAO;
import cl.k12.quiz.dao.UnitDAO;
import cl.k12.quiz.dao.impl.QuestionHibernateDAO;
import cl.k12.quiz.dao.impl.QuizResultHibernateDAO;
import cl.k12.quiz.dao.impl.UnitHibernateDAO;
import cl.k12.quiz.model.QuizStatus;
import cl.k12.quiz.model.entities.Content;
import cl.k12.quiz.model.entities.Question;
import cl.k12.quiz.model.entities.Quiz;
import cl.k12.quiz.model.entities.QuizSection;
import cl.k12.quiz.model.entities.QuizSectionResult;
import cl.k12.quiz.model.entities.Result;
import cl.k12.quiz.model.entities.Unit;
import cl.k12.quiz.pages.ViewResult;
import cl.k12.quiz.services.QuestionManager;
import cl.k12.quiz.services.QuizManager;

import static org.apache.commons.lang.StringEscapeUtils.escapeHtml;

/**
 * @author raul
 * @author john
 * 
 */
public class QuizManagerImpl implements QuizManager {

	private DAOFactory daoFactory;
	
	private QuestionDAO questionDAO;
	
	private QuizResultDAO resultDAO;

	@SuppressWarnings("rawtypes")
	private QuestionManager questionManager;

	public UserSessionStateSource userSessionStateSource;
	
	private HTML2TextParser html2TextParser;
	
	private EmailService emailService;
	private LocalizedMessages localizedMessages;
	private PageRenderLinkSource pageRenderLinkSource;
	private TemplateService templateService;
	private AssetSource assetSource;
	private SiteLoader siteLoader;
	private static final int ESTIMATED_OUTPUT_BYTES = 2500;
	
	private static final String EMPTY = "";
	private String emailTemplateFilename;

	public QuizManagerImpl(DAOFactory daoFactory, 
			@SuppressWarnings("rawtypes") QuestionManager questionManager, 
			UserSessionStateSource userSessionStateSource, 
			HTML2TextParser html2TextParser,
			EmailService emailService,
			LocalizedMessages localizedMessages,
			PageRenderLinkSource pageRenderLinkSource,
			@FreeMarker TemplateService templateService,
			AssetSource assetSource,
			SiteLoader siteLoader
			) {
		this.daoFactory = daoFactory;
		questionDAO = daoFactory.getGenericDAO(QuestionHibernateDAO.class);
		resultDAO = daoFactory.getGenericDAO(QuizResultHibernateDAO.class);
		this.questionManager = questionManager;
		this.userSessionStateSource = userSessionStateSource;
		this.html2TextParser = html2TextParser;
		this.emailService = emailService;
		this.localizedMessages = localizedMessages;
		this.pageRenderLinkSource = pageRenderLinkSource;
		this.templateService = templateService;
		this.assetSource = assetSource;
		this.siteLoader = siteLoader;
		emailTemplateFilename = getClass().getPackage().getName().replace('.', '/') + "/" + "quizResultEmail.ftl";
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cl.k12.quiz.services.QuizManager#initialize(cl.k12.quiz.entities.Quiz)
	 */
	@Override
	public Quiz initialize(Quiz quiz) {
		quiz.setStatus(QuizStatus.DESIGNING);
		quiz.setAllowAnonymousUsers(true);
		
		/*
		 * TODO: Mientras no haya selector de contenidos asigno
		 * todos los contenidos de las unidades del
		 * curso y materia elegido
		 */
		List<Content> quizContents = quiz.getContents();
		if (quizContents.isEmpty()) {
			UnitDAO uDao = daoFactory.getGenericDAO(UnitHibernateDAO.class);
			List<Unit> units = uDao.findFor(quiz.getGrade(), quiz.getSubject());
			for (Unit unit : units) {
				quizContents.addAll(unit.getContents());
			}
		}
		if (quizContents.isEmpty()) {
			throw new RuntimeException("No hay contenidos para la asignatura del nivel elegido");
		}
		
		// for (QuizSection questionsSection : quiz.getSections()) {
		// questionsSectionGenerator.initializeQuestionsSection(questionsSection);
		// }
		return quiz;
	}

	/* (non-Javadoc)
	 * @see cl.k12.quiz.services.QuizManager#publish(cl.k12.quiz.model.entities.Quiz)
	 */
	@Override
	public Quiz publish(Quiz quiz) {
		quiz.setStatus(QuizStatus.OPEN);
		quiz.setPublishedDate(new Date());
		return null;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see cl.k12.quiz.services.QuizManager#createQuestion()
	 */
	@SuppressWarnings("unchecked")
	@Override
	public Question createQuestion(QuizSection<?> section) {
		Question newQuestion = questionManager.createQuestion(SafeCast.unproxy(section));
		// newQuestion.setAuthor(userSessionStateSource.getCurrentUser());
		// questionDAO.doSave(newQuestion);
		return newQuestion;
	}
	
	@Override
	public void completeNewQuestion(Question question) {
		question.setAuthor(userSessionStateSource.getCurrentUser());
		question.setCreatedAt(new Date());
		question.setLastModified(question.getCreatedAt());
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cl.k12.quiz.services.QuizManager#saveQuestion(cl.k12.quiz.entities.Question
	 * )
	 */
	@Override
	public void saveQuestion(Question question) {
		question.setPlainText(html2TextParser.parse(question.getContainer().getText(), 200));
		questionDAO.doSave(question);
		// FIXME: esto cambio por el modelo, así que hay que arreglarlo
		// try {
		// embeddedResourceManager.save(Arrays.asList((EmbeddedResourceContainer)question.getContainer()),
		// question.getQuizSection().getQuiz(), getEmbeddedResourceTypes());
		// } catch (CantHandleEmbeddedResourceTypeException e) {
		// e.printStackTrace();
		// }
		// questionDAO.doSave(question);
	}

	@SuppressWarnings("unchecked")
	@Override
	public void deleteQuestion(Question question) {
		questionManager.deleteQuestion(question);
	}
	
	@Override
	public void deleteQuestion(QuizSection<? extends Question> section, Question question) {
		if (section != null) {
			List<?> questions = section.getQuestions();
			if (questions.contains(question)) {
				questions.remove(question);
			}
			daoFactory.flush();
		}
		deleteQuestion(question);
		daoFactory.commit();
	}

	private static final Random SEED_GENERATOR = new Random();
	
	@Override
	@SuppressWarnings("unchecked")
	public Result createResultFor(Quiz quiz, AnonymousUser anonymousUser) {
		Result result = new Result();
		result.setAnonymousUser(anonymousUser);
		result.setCreatedAt(new Date());
		result.setQuiz(quiz);
		result.setSeed(SEED_GENERATOR.nextLong());
		for (QuizSection<?> quizSection : quiz.getSections()) {
			QuizSectionResult<?> quizSectionResult = questionManager.createQuestionSectionResult(quizSection);
			result.getSectionResults().put(quizSection, quizSectionResult);
			// no habrán respuestas a todas las preguntas, por lo que es innecesario crearlas todas
//			for (Question question : quizSection.getQuestions()) {
//				Answer<?> answer = questionManager.createAnswer(question);
//				result.getQuestionResults().put(question, answer);
//			}
		}
		resultDAO.doSave(result);
		return result;
	}
	
	/* (non-Javadoc)
	 * @see cl.k12.quiz.services.QuizManager#gradeResult(cl.k12.quiz.model.entities.Quiz, cl.k12.quiz.model.entities.Result)
	 */
	@SuppressWarnings("unchecked")
	@Override
	public void gradeResult(Result result) {
		Quiz quiz = result.getQuiz();
		for (@SuppressWarnings("rawtypes") QuizSection section : quiz.getSections()) {
			questionManager.qualifySectionResult(result.getSectionResults().get(section), result.getQuestionResults());
		}
		updateScore(result);
	}
	
	/* (non-Javadoc)
	 * @see cl.k12.quiz.services.QuizManager#computeUniqueCode(cl.k12.quiz.model.entities.Result)
	 */
	@Override
	public String computeUniqueCode(Result result) {
		if (result == null) {
			return EMPTY;
		}
		//elegi MD4 porque es el mas rápido
		return Encrypter.MD5(Long.toString(result.getSeed()));
	}
	
	@SuppressWarnings("rawtypes")
	@Override
	public void updateScore(Result result) {
		Quiz quiz = result.getQuiz();
		double score = 0.0;
		for (QuizSection section : quiz.getSections()) {
			QuizSectionResult sectionResult = result.getSectionResults().get(section);
			score += sectionResult.getPartialScore();
		}
		result.setScore(new Float(score));
		final byte minQualification = quiz.getMinimumQualification(); 
		final double passRate = quiz.getDemandLevel() / 100.0; 
		final double maximumScore = quiz.getMaximumScore();
		result.setQualification(new Float(calculateQualification(minQualification, passRate, maximumScore, score)));
	}
	
	/* (non-Javadoc)
	 * @see cl.k12.quiz.services.QuizManager#updateAllScoresFor(cl.k12.quiz.model.entities.Quiz)
	 */
	@Override
	public void updateAllScoresFor(Quiz quiz) {
		List<Result> results = resultDAO.findFor(quiz);
		for (Result result : results) {
			if (result.getScore() != null) {
				updateScore(result);
			}
		}
		
	}
	
	/* (non-Javadoc)
	 * @see cl.k12.quiz.services.QuizManager#calculateQualification(double, double, double, double)
	 */
	@Override
	public double calculateQualification(final double minQualification, final double passRate, final double maximumScore, final double score) {
//		System.out.println("calculateQualification(minQualification:"+minQualification+", passRate:"+passRate+", maximumScore:"+maximumScore+", score:"+score+")");
		final double x = score;
		if (x <= 0) { 
			return minQualification;
		}
		final double passScore = passRate * maximumScore;
		if (x <= passScore) {
			return (4 - minQualification)/passScore * x + minQualification;
		}
		if (x < maximumScore) {
			return 3/(maximumScore - passScore) * x + (4 - 7 * passRate)/(1 - passRate);
		}
		return 7;
	}
	
	@Override
	public void sendResult(final Result result) throws MessagingException {
		String fullName = null, emailAddress = null;
		if (result.getUser() != null) {
			fullName = result.getUser().getCompleteName();
		} else if (result.getAnonymousUser() != null) {
			fullName = result.getAnonymousUser().getName();
		}
		if (result.getUser() != null) {
			emailAddress = result.getUser().getEmail();
		} else if (result.getAnonymousUser() != null) {
			emailAddress = result.getAnonymousUser().getEmailAddress();
		}
		sendResult(result, fullName, emailAddress);
	}
	@Override
	public void sendResult(final Result result, final String fullName, final String emailAddress) throws MessagingException {
		Messages messages = getMessages();
		if (result == null || result.getCompletedAt() == null) {
			//no puedo notificar de este resultado!
			throw new IllegalArgumentException(messages.get("cantSendIncomplete"));
		}
		if (fullName == null || fullName.isEmpty() || emailAddress == null || emailAddress.isEmpty()) {
			//no puedo notificar de este resultado!
			throw new IllegalArgumentException(messages.get("cantSendWithoutUser"));
		}
		String url = pageRenderLinkSource.createPageRenderLinkWithContext(ViewResult.class, result, computeUniqueCode(result)).toAbsoluteURI();
		Date completedAt = result.getCompletedAt();
		String subject = messages.format("emailSubject",result.getQuiz().getTitle(),FormatUtils.getDateTimeFormat().format(completedAt));
//		String plainContent = messages.format("emailContent",fullName,result.getQuiz().getTitle(),dateTime,url);
		SimpleMessage message = SimpleMessage.build(emailAddress, subject, "");
		
		
		Map<String,Object> params = new HashMap<String,Object>();
		params.put("title", escapeHtml(result.getQuiz().getTitle()));
		params.put("fullName", escapeHtml(fullName));
		params.put("url", url);
		params.put("dateTime", escapeHtml(FormatUtils.getLongDateTimeFormat().format(completedAt)));
		params.put("siteName", escapeHtml(siteLoader.getThisSite().getName()));
		params.put("emailAddress", emailAddress);
		
		
		ByteArrayOutputStream out = new ByteArrayOutputStream(ESTIMATED_OUTPUT_BYTES);
		try {
			templateService.mergeDataWithStream(getEmailTemplate(), out, params);
		} catch (IOException e1) {
			throw new RuntimeException(e1);
		}
		String htmlMessage = out.toString(); //ya no me importa el encoding porque todo esta as&iacute;
		
		message.setHTMLContent(htmlMessage);
		
		message.setReplyTo("no-reply@k12.cl");
		emailService.sendMail(message, MailAccount.PLATAFORMA_ING);
	}
	
	private InputStream getEmailTemplate() throws IOException {
		Asset emailTemplateAsset = assetSource.getClasspathAsset(emailTemplateFilename);
		return emailTemplateAsset.getResource().openStream();
	}
	
	private Messages getMessages() {
		return localizedMessages.forClass(getClass());
	}
}

/*
 * short questionsQuantity = quiz.getDefaultQuestionsQuantity(); Class<? extends
 * Question> questionsClass = MultipleChoiceQuestion.class; Question question;
 * try { while(questionsQuantity-- > 0) { question =
 * (Question)questionsClass.newInstance();
 * 
 * question.initialize(quiz.getDefaultAlternativesQuantity());
 * questionsSection.getQuestions().add(question); } } catch
 * (InstantiationException e) { } catch (IllegalAccessException e) { }
 */