package cl.k12.quiz;

import cl.k12.core.model.entities.ResourceType;

public final class ResourceTypes {
	public static final ResourceType quizType = new ResourceType("Quiz", (short) 1, "Evaluación", ResourceTypes.class.getPackage().getName().replace(".", "/")
			+ "/assets/images/quiz.png");
}
