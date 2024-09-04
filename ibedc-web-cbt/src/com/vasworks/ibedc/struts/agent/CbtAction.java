package com.vasworks.ibedc.struts.agent;

import java.util.List;

import com.vasworks.ibedc.model.CaptureSchedule.CaptureType;
import com.vasworks.ibedc.model.CbtQuestion;
import com.vasworks.ibedc.model.EnumerationAgent;
import com.vasworks.ibedc.struts.AgentAction;

public class CbtAction extends AgentAction {

	/**
	 * 
	 */
	private static final long serialVersionUID = 3044965041941202832L;
	
	private CaptureType captureType;

	private List<Character> chosenOptions;
	
	private CbtQuestion question;
	
	@Override
	public void prepare() {
	}

	@Override
	public String execute() {
		EnumerationAgent agent = (EnumerationAgent) getUser();

		Long testId = agentService.fetchDayAgentActiveTest(getUser().getId(), agent.getCaptureType() != null ? agent.getCaptureType() : captureType);

		String page = SUCCESS;
		if (testId != null) {
			session.put("test_id", testId);
			question = agentService.fetchNextQuestion(getUser().getId(), testId, chosenOptions, false);
			session.put("test_question_id", question.getId());
		} else {
			addActionMessage("You do not have any running tests for today.");
			page = ERROR;
		}

		return page;
	}

	public String save() {
		question = agentService.fetchNextQuestion(getUser().getId(), (Long) session.get("test_id"), chosenOptions, false);

		String page = SUCCESS;
		if (question != null) {
			session.put("test_question_id", question.getId());
		} else {
			addActionMessage("You have completed your test for today.");
			page = ERROR;
		}

		return page;
	}

	public CaptureType getCaptureType() {
		return captureType;
	}

	public void setCaptureType(CaptureType captureType) {
		this.captureType = captureType;
	}

	public List<Character> getChosenOptions() {
		return chosenOptions;
	}

	public void setChosenOptions(List<Character> chosenOptions) {
		this.chosenOptions = chosenOptions;
	}

	public CbtQuestion getQuestion() {
		return question;
	}
}
