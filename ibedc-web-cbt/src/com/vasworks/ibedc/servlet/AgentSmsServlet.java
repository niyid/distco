package com.vasworks.ibedc.servlet;

import java.io.IOException;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.HttpRequestHandler;

import com.vasworks.ibedc.service.AgentService;

/**
 * Servlet implementation class AgentSmsServlet
 */
@Component("sms")
public class AgentSmsServlet implements HttpRequestHandler {
	public static final Log LOG = LogFactory.getLog(AgentSmsServlet.class);
	
	@Autowired
	private AgentService agentService;

	public void setAgentService(AgentService agentService) {
		this.agentService = agentService;
	}

	/**
     * @see HttpServlet#HttpServlet()
     */
    public AgentSmsServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	@Override
	public void handleRequest(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		LOG.debug("handleRequest - " + request);
		
		String originator = request.getParameter("phone");
		String requestCommand = request.getParameter("text");
		
		Map<String, String> msgMap = agentService.processCommand(originator, requestCommand);
		
		LOG.debug("msgMap - " + msgMap);
	}
}
