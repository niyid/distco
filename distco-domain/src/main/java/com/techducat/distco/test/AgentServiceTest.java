package com.techducat.distco.test;

import java.util.List;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import com.techducat.distco.service.AgentService;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations={"/applicationContext.xml"})
public class AgentServiceTest {
	
	@Autowired
	private AgentService agentService;
	
	@Test
	public void test() {
		List<Object[]> streets = agentService.listNearbyStreets(6.61100955,3.31960959);
		
		for(Object[] s : streets) {
			System.out.println("ID: " + s[0] + " NAME: " + s[1]);
		}
	}
}
