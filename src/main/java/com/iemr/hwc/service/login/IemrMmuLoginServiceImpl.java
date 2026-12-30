/*
* AMRIT – Accessible Medical Records via Integrated Technologies 
* Integrated EHR (Electronic Health Records) Solution 
*
* Copyright (C) "Piramal Swasthya Management and Research Institute" 
*
* This file is part of AMRIT.
*
* This program is free software: you can redistribute it and/or modify
* it under the terms of the GNU General Public License as published by
* the Free Software Foundation, either version 3 of the License, or
* (at your option) any later version.
*
* This program is distributed in the hope that it will be useful,
* but WITHOUT ANY WARRANTY; without even the implied warranty of
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
* GNU General Public License for more details.
*
* You should have received a copy of the GNU General Public License
* along with this program.  If not, see https://www.gnu.org/licenses/.
*/
package com.iemr.hwc.service.login;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.gson.Gson;
import com.iemr.hwc.data.login.MasterVan;
import com.iemr.hwc.data.login.ServicePointVillageMapping;
import com.iemr.hwc.data.login.UserVanSpDetails_View;
import com.iemr.hwc.repo.login.FacilityLoginRepo;
import com.iemr.hwc.repo.login.MasterVanRepo;
import com.iemr.hwc.repo.login.ServicePointVillageMappingRepo;
import com.iemr.hwc.repo.login.UserParkingplaceMappingRepo;
import com.iemr.hwc.repo.login.UserVanSpDetails_View_Repo;
import com.iemr.hwc.repo.login.VanServicepointMappingRepo;
import com.iemr.hwc.utils.response.OutputResponse;

@Service
public class IemrMmuLoginServiceImpl implements IemrMmuLoginService {

	private UserParkingplaceMappingRepo userParkingplaceMappingRepo;
	private MasterVanRepo masterVanRepo;
	private VanServicepointMappingRepo vanServicepointMappingRepo;
	private ServicePointVillageMappingRepo servicePointVillageMappingRepo;
	private UserVanSpDetails_View_Repo userVanSpDetails_View_Repo;
	private FacilityLoginRepo facilityLoginRepo;

	@Autowired
	public void setFacilityLoginRepo(FacilityLoginRepo facilityLoginRepo) {
		this.facilityLoginRepo = facilityLoginRepo;
	}

	@Autowired
	public void setUserVanSpDetails_View_Repo(UserVanSpDetails_View_Repo userVanSpDetails_View_Repo) {
		this.userVanSpDetails_View_Repo = userVanSpDetails_View_Repo;
	}

	@Autowired
	public void setUserParkingplaceMappingRepo(UserParkingplaceMappingRepo userParkingplaceMappingRepo) {
		this.userParkingplaceMappingRepo = userParkingplaceMappingRepo;
	}

	@Autowired
	public void setMasterVanRepo(MasterVanRepo masterVanRepo) {
		this.masterVanRepo = masterVanRepo;
	}

	@Autowired
	public void setVanServicepointMappingRepo(VanServicepointMappingRepo vanServicepointMappingRepo) {
		this.vanServicepointMappingRepo = vanServicepointMappingRepo;
	}

	@Autowired
	public void setServicePointVillageMappingRepo(ServicePointVillageMappingRepo servicePointVillageMappingRepo) {
		this.servicePointVillageMappingRepo = servicePointVillageMappingRepo;
	}

	@Override
	public String getUserServicePointVanDetails(Integer userID) {
		// System.out.println("hello");
		Map<String, ArrayList<Map<String, Object>>> responseMap = new HashMap<>();
		List<Object[]> parkingPlaceList = userParkingplaceMappingRepo.getUserParkingPlce(userID);
		Set<Integer> ppS = new HashSet<>();
		ArrayList<Map<String, Object>> parkingPlaceLocationList = new ArrayList<>();
		if (parkingPlaceList.size() > 0) {
			Map<String, Object> parkingPlaceLocationMap;
			for (Object[] obj : parkingPlaceList) {
				ppS.add((Integer) obj[0]);
				parkingPlaceLocationMap = new HashMap<String, Object>();
				parkingPlaceLocationMap.put("stateID", obj[1]);
				parkingPlaceLocationMap.put("stateName", obj[2]);
				parkingPlaceLocationMap.put("districtID", obj[3]);
				parkingPlaceLocationMap.put("districtName", obj[4]);
				parkingPlaceLocationMap.put("blockID", obj[5]);
				parkingPlaceLocationMap.put("blockName", obj[6]);
				parkingPlaceLocationList.add(parkingPlaceLocationMap);
			}
			// System.out.println("hello");
			List<Object[]> vanList = masterVanRepo.getUserVanDatails(ppS);
			Map<String, Object> vMap;
			ArrayList<Map<String, Object>> vanListResponse = new ArrayList<>();
			if (vanList.size() > 0) {
				for (Object[] obj : vanList) {
					vMap = new HashMap<String, Object>();
					vMap.put("vanID", obj[0]);
					vMap.put("vanNO", obj[1]);
					vanListResponse.add(vMap);
				}
			} else {
				vMap = new HashMap<String, Object>();
				vanListResponse.add(vMap);
			}
			// System.out.println("hello");

			List<Object[]> servicePointList = vanServicepointMappingRepo.getuserSpSessionDetails(ppS);
			Map<String, Object> spMap;
			ArrayList<Map<String, Object>> servicePointListResponse = new ArrayList<>();
			if (servicePointList.size() > 0) {
				for (Object[] obj : servicePointList) {
					spMap = new HashMap<String, Object>();
					spMap.put("servicePointID", obj[0]);
					spMap.put("servicePointName", obj[1]);
					spMap.put("sessionType", obj[2]);
					servicePointListResponse.add(spMap);
				}
			} else {
				spMap = new HashMap<String, Object>();
				servicePointListResponse.add(spMap);
			}

			responseMap.put("userVanDetails", vanListResponse);
			responseMap.put("userSpDetails", servicePointListResponse);
			responseMap.put("parkingPlaceLocationList", parkingPlaceLocationList);

			// System.out.println("hello");

		}
		return new Gson().toJson(responseMap);
	}

	@Override
	public String getServicepointVillages(Integer servicePointID) {
		List<Object[]> servicePointVillageList = servicePointVillageMappingRepo.getServicePointVillages(servicePointID);

		ArrayList<ServicePointVillageMapping> villageList = new ArrayList<ServicePointVillageMapping>();
		if (servicePointVillageList.size() > 0) {
			ServicePointVillageMapping VillageMap;
			for (Object[] obj : servicePointVillageList) {
				VillageMap = new ServicePointVillageMapping((Integer) obj[0], (String) obj[1]);
				villageList.add(VillageMap);
			}
		}

		return new Gson().toJson(villageList);
	}

	@Override
	public String getUserVanSpDetails(Integer userID, Integer providerServiceMapID) {
		Map<String, Object> resMap = new HashMap<>();
		ArrayList<UserVanSpDetails_View> userVanSpDetails_ViewList = new ArrayList<>();

		// First: check m_UserServiceRoleMapping for facilityID (facility-based users)
		Object[] facilityResult = facilityLoginRepo.getUserFacilityDetails(userID, providerServiceMapID);
		if (facilityResult != null && facilityResult.length > 0 && facilityResult[0] != null) {
			// Native query with LIMIT 1 may return Object[] where first element is the row
			Object[] facilityDetails;
			if (facilityResult[0] instanceof Object[]) {
				facilityDetails = (Object[]) facilityResult[0];
			} else {
				facilityDetails = facilityResult;
			}
			if (facilityDetails != null && facilityDetails.length > 0 && facilityDetails[0] != null) {
				UserVanSpDetails_View facilityEntry = new UserVanSpDetails_View();
				facilityEntry.setUserID(userID);
				facilityEntry.setFacilityID((Integer) facilityDetails[0]);
				facilityEntry.setProviderServiceMapID(providerServiceMapID);
				facilityEntry.setVanNoAndType((String) facilityDetails[1]); // facilityName
				facilityEntry.setVanSession((short) 3);
				userVanSpDetails_ViewList.add(facilityEntry);
			}
		}

		// Fallback: if no facilityID in role mapping, try Van view (MMU/TM users)
		if (userVanSpDetails_ViewList.isEmpty()) {
			ArrayList<Object[]> objList = userVanSpDetails_View_Repo.getUserVanSpDetails_View(userID, providerServiceMapID);
			if (objList != null && objList.size() > 0) {
				for (Object[] objArray : objList) {
					UserVanSpDetails_View userVanSpDetails_ViewOBJ = new UserVanSpDetails_View((Integer) objArray[0],
							(Integer) objArray[1], (String) objArray[2], (Short) objArray[3], (Integer) objArray[4],
							(String) objArray[5], (Integer) objArray[6], (Integer) objArray[7], 0);
					userVanSpDetails_ViewList.add(userVanSpDetails_ViewOBJ);
				}
			}
			// No van mapping either — check if this user has a role mapping with null facilityID
			// That means they are a facility-based (HWC) user not yet mapped by admin.
			// Failing here is correct — letting them in would give a broken empty worklist.
			if (userVanSpDetails_ViewList.isEmpty()) {
				Integer unmapped = facilityLoginRepo.countUnmappedFacilityUser(userID, providerServiceMapID);
				if (unmapped != null && unmapped > 0) {
					throw new RuntimeException(
							"No facility mapped for this user. Please contact admin to complete the facility mapping.");
				}
			}
		}

		resMap.put("UserVanSpDetails", userVanSpDetails_ViewList);

		// Location details from parking place (for old Van-based users)
		Map<String, Object> parkingPlaceLocationMap = new HashMap<>();
		List<Object[]> parkingPlaceList = userParkingplaceMappingRepo.getUserParkingPlce(userID);
		if (parkingPlaceList != null && parkingPlaceList.size() > 0) {
			Object[] obj1 = parkingPlaceList.get(0);
			parkingPlaceLocationMap.put("parkingPlaceID", obj1[0]);
			parkingPlaceLocationMap.put("stateID", obj1[1]);
			parkingPlaceLocationMap.put("stateName", obj1[2]);
			parkingPlaceLocationMap.put("districtID", obj1[3]);
			parkingPlaceLocationMap.put("districtName", obj1[4]);
			parkingPlaceLocationMap.put("blockID", obj1[5]);
			parkingPlaceLocationMap.put("blockName", obj1[6]);
		}
		resMap.put("UserLocDetails", parkingPlaceLocationMap);

		return new Gson().toJson(resMap);
	}

	@Override
	public String getUserFacilityOnlyDetails(Integer userID, Integer providerServiceMapID) {
		Map<String, Object> resMap = new HashMap<>();
		ArrayList<UserVanSpDetails_View> userVanSpDetails_ViewList = new ArrayList<>();

		Object[] facilityResult = facilityLoginRepo.getUserFacilityDetails(userID, providerServiceMapID);
		if (facilityResult != null && facilityResult.length > 0 && facilityResult[0] != null) {
			Object[] facilityDetails;
			if (facilityResult[0] instanceof Object[]) {
				facilityDetails = (Object[]) facilityResult[0];
			} else {
				facilityDetails = facilityResult;
			}
			if (facilityDetails != null && facilityDetails.length > 0 && facilityDetails[0] != null) {
				UserVanSpDetails_View facilityEntry = new UserVanSpDetails_View();
				facilityEntry.setUserID(userID);
				facilityEntry.setFacilityID((Integer) facilityDetails[0]);
				facilityEntry.setProviderServiceMapID(providerServiceMapID);
				facilityEntry.setVanNoAndType((String) facilityDetails[1]);
				facilityEntry.setVanSession((short) 3);
				userVanSpDetails_ViewList.add(facilityEntry);
			}
		}

		// No facilityID mapped — no fallback to van. HWC users must have facilityID.
		if (userVanSpDetails_ViewList.isEmpty()) {
			throw new RuntimeException(
					"No facility mapped for this user. Please contact admin to complete the facility mapping.");
		}

		resMap.put("UserVanSpDetails", userVanSpDetails_ViewList);
		return new Gson().toJson(resMap);
	}

	/* created by = DU20091017 */

	@Override
	public String getUserSpokeDetails (Integer psmId)  {
		MasterVan mVan;
		ArrayList<MasterVan> vanMasterList = new ArrayList<>();
		mVan = new MasterVan(0, "All");
		vanMasterList.add(mVan);
		ArrayList<Object[]> vanMaster = masterVanRepo.getVanMaster(psmId);

		if (vanMaster != null && vanMaster.size() > 0) {
			for (Object[] arr : vanMaster) {
				mVan = new MasterVan((Integer) arr[0], (String) arr[1]);
				vanMasterList.add(mVan);
			}
		}
		return new Gson().toJson(vanMasterList);
	}
}
