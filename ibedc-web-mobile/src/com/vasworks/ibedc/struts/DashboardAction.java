package com.vasworks.ibedc.struts;

import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.struts2.interceptor.validation.SkipValidation;
import org.apache.struts2.json.JSONException;
import org.apache.struts2.json.JSONUtil;

import com.vasworks.ibedc.model.EnumerationAgent;
import com.vasworks.ibedc.model.GeoDistrict;
import com.vasworks.security.Authorize;

// TODO: Auto-generated Javadoc
/**
 * The Class DashboardAction.
 */
public class DashboardAction extends AgentAction {

	/** The Constant serialVersionUID. */
	private static final long serialVersionUID = -45564564536L;

	/** The Constant log. */
	private static final Log LOG = LogFactory.getLog(DashboardAction.class);

	private String jsonScheduleAddressItems;

	private String jsonScheduleCustomerItems;

	private String jsonSchedulePolygonItems;
	
	private int addressItemsSize;
	
	private int polygonItemsSize;
	
	private int customerItemsSize;

	/*
	 * (non-Javadoc)
	 * 
	 * @see com.vasworks.struts.BaseAction#prepare()
	 */
	@Override
	@SkipValidation
	public void prepare() {
		LOG.debug("prepare()");

	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see com.opensymphony.xwork2.ActionSupport#execute()
	 */
	@SkipValidation
	public String execute() {
		LOG.debug("execute()");

		String forwardId = SUCCESS;

		List<Object[]> list;
		if (getUser() != null) {
			session.put("districtId", ((EnumerationAgent) getUser()).getEnumerationArea().getId());

			try {
				list = agentService.preFetchAgentScheduleAddressItems(getUser().getId());
				addressItemsSize = list.size();
				jsonScheduleAddressItems = JSONUtil.serialize(list);
			} catch (JSONException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			try {
				list = agentService.preFetchAgentScheduleCustomerItems(getUser().getId());
				customerItemsSize = list.size();
				jsonScheduleCustomerItems = JSONUtil.serialize(list);
			} catch (JSONException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			try {
				list = agentService.preFetchAgentSchedulePolygonItems(getUser().getId());
				polygonItemsSize = list.size();
				jsonSchedulePolygonItems = JSONUtil.serialize(list);
			} catch (JSONException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		} else {
			forwardId = "login";
		}

		if (Authorize.hasAny("ROLE_OPERATOR")) {
			LOG.info("Redirecting to ROLE_OPERATOR role home screen...");
			session.put("basket_id", getUser().getId());
			forwardId = SUCCESS;
		} else if (Authorize.hasAny("ROLE_AGENT")) {
			LOG.info("Redirecting to MEMBER role home screen...");
			session.put("basket_id", getUser().getId());
			forwardId = SUCCESS;
		} else if (Authorize.hasAny("ROLE_ADMIN")) {
			LOG.info("Redirecting to ADMIN role home screen...");
			forwardId = SUCCESS;
		} else if (Authorize.hasAny("ROLE_ANONYMOUS")) {
			LOG.info("Redirecting to ROLE_ANONYMOUS role home screen...");
			forwardId = INPUT;
		}

		try {
		} catch (Exception e) {
			LOG.error("save", e);
			e.printStackTrace();
			addActionError("An error occurred. Contact your administrator for more information.");
			forwardId = ERROR;
		}
		return forwardId;
	}

	@SuppressWarnings("unchecked")
	public List<GeoDistrict> getDistrictLov() {
		return (List<GeoDistrict>) agentService.list(GeoDistrict.class);
	}

	public String getJsonScheduleAddressItems() {
		return jsonScheduleAddressItems;
	}

	public String getJsonScheduleCustomerItems() {
		return jsonScheduleCustomerItems;
	}

	public String getJsonSchedulePolygonItems() {
		return jsonSchedulePolygonItems;
	}

	public void setJsonSchedulePolygonItems(String jsonSchedulePolygonItems) {
		this.jsonSchedulePolygonItems = jsonSchedulePolygonItems;
	}

	public int getCustomerItemsSize() {
		return customerItemsSize;
	}

	public int getAddressItemsSize() {
		return addressItemsSize;
	}

	public int getPolygonItemsSize() {
		return polygonItemsSize;
	}
}
