package com.kabaddi.broadcaster;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.MalformedURLException;
import java.text.SimpleDateFormat;
import java.time.Month;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import javax.xml.parsers.FactoryConfigurationError;
import javax.xml.parsers.ParserConfigurationException;
import org.xml.sax.SAXException;
import com.kabaddi.service.KabaddiService;
import com.kabaddi.util.KabaddiFunctions;
import com.kabaddi.util.KabaddiUtil;
import com.fasterxml.jackson.core.exc.StreamReadException;
import com.fasterxml.jackson.databind.DatabindException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kabaddi.containers.LowerThird;
import com.kabaddi.containers.Scene;
import com.kabaddi.containers.ScoreBug;
import com.kabaddi.model.Api_pre_match;
import com.kabaddi.model.Bugs;
import com.kabaddi.model.Configurations;
import com.kabaddi.model.Fixture;
import com.kabaddi.model.Ground;
import com.kabaddi.model.InfobarStats;
import com.kabaddi.model.LeagueTable;
import com.kabaddi.model.LeagueTeam;
import com.kabaddi.model.Match;
import com.kabaddi.model.NameSuper;
import com.kabaddi.model.PlayByRaids;
import com.kabaddi.model.Player;
import com.kabaddi.model.PlayerInfo;
import com.kabaddi.model.PlayerPreMatchData;
import com.kabaddi.model.PlayerStats;
import com.kabaddi.model.Staff;
import com.kabaddi.model.VariousText;
import com.kabaddi.model.Team;

public class UPKL extends Scene {

	public String session_selected_broadcaster = KabaddiUtil.UPKL;

	public ScoreBug scorebug = new ScoreBug();
	public LowerThird lowerThird;
	public String which_graphics_onscreen = "";
	public String photo_path = "C:\\\\Images\\\\UPKL\\\\Photos\\\\";
	private String local_photo_path = "\\\\c\\\\Images\\\\UPKL\\\\Photos\\\\";
	public String excel_photo_path = "C:\\\\Images\\\\UPKL\\\\KPI\\\\";
	private String local_excel_photo_path = "\\\\c\\\\Images\\\\UPKL\\\\KPI\\\\";
	public String logo_path = "IMAGE*/Default/Essentials/Badge/";
	public String base_path = "IMAGE*/Default/Essentials/Base/";
	public String text_path = "IMAGE*/Default/Essentials/Text/";
	private String status = "";
	public int which_side = 0,Lt_FF_WhichSide = 1;
	public String data = "",containerName = "",value = "";
	public boolean doOrDieOnScreen = false, superDirectorOnScreen = false, bigEventonScreen = false;
	public String audioenabled = "FALSE";
	public String apienabled = "FALSE";
	public ObjectMapper objectMapper = new ObjectMapper(); 
	public LeagueTable leagueTable = null;
	public List<PlayerPreMatchData> pastAndCurrMatchDataList = null;
	public List<Player> Playing_Seven,otherSquad;
	public Team LineUp_Team;
	public Match mtch=new Match();
	
	public UPKL() {
		super();
	}
	
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}

	public ScoreBug updateScoreBug(List<Scene> scenes,KabaddiService kabaddiService, Match match, Match swapMatch, PrintWriter print_writer)throws InterruptedException, 
		MalformedURLException, IOException, SAXException, ParserConfigurationException, FactoryConfigurationError {
		if (scorebug.isScorebug_on_screen() == true) {
			scorebug = populateScoreBug(true, scorebug, print_writer, scenes.get(0).getScene_path(),2, swapMatch,session_selected_broadcaster);
		}
		return scorebug;
	}
	
	public Object ProcessGraphicOption(String whatToProcess,List<PlayerPreMatchData> pastAndCurrMatchData, Match match, Match swapMatch, Api_pre_match api_pre_match, KabaddiService kabaddiService, PrintWriter print_writer, 
			List<Scene> scenes, String valueToProcess,Configurations config)throws InterruptedException, NumberFormatException, MalformedURLException, IOException, JAXBException, 
			SAXException, ParserConfigurationException, FactoryConfigurationError {
		
		switch (whatToProcess.toUpperCase()) {
		case "NAMESUPER_DB_GRAPHIC_OPTIONS":
			return objectMapper.writeValueAsString(kabaddiService.getNameSupers()).toString();
		case "EXCEL_LT_GRAPHICS_OPTION":
			return objectMapper.writeValueAsString(KabaddiFunctions.ReadExcel(KabaddiUtil.LT_EXCEL).keySet()).toString();
		case "FF_MATCH_PROMO_GRAPHIC_OPTIONS": case "LT_MATCH_PROMO_GRAPHIC_OPTIONS":
			return objectMapper.writeValueAsString(KabaddiFunctions.processAllFixtures(kabaddiService)).toString();
		case "STAFF_GRAPHICS-OPTIONS":
			return objectMapper.writeValueAsString(kabaddiService.getStaffs()).toString();
		case "INFOBAR_FREETEXT_GRAPHICS-OPTIONS":
			return objectMapper.writeValueAsString(kabaddiService.getInfobarStats()).toString();
		case "BUGS_DB_GRAPHIC_OPTIONS":
			return objectMapper.writeValueAsString(kabaddiService.getBugs()).toString();
		case "FF_TEAM_SQUAD-OPTION":
			return objectMapper.writeValueAsString(kabaddiService.getTeams()).toString();
		//scorebug
		case "POPULATE-INFOBAR-IDENT": case "POPULATE-INFOBAR-IDENT_DATA": case "POPULATE-SCOREBUG": case "POPULATE-RAIDER": case "POPULATE-RAIDER_STATS": 
		case "POPULATE-INFOBAR-H2H": case "POPULATE-INFOBAR-PB": case "POPULATE-INFOBAR-FREETEXT": case "POPULATE-HOME_NEXT_REVIVAL": case "POPULATE-AWAY_NEXT_REVIVAL":
		case "POPULATE-INFOBAR-HOME_TIME_OUT": case "POPULATE-INFOBAR-AWAY_TIME_OUT": case "POPULATE-INFOBAR-HOME_DEFENDER": case "POPULATE-INFOBAR-AWAY_DEFENDER":
		
		//FF
		case "POPULATE-FF-MATCHID": case "POPULATE-FF-SCORELINE": case "POPULATE-FF_MATCH_PROMO": case "POPULATE-FF-MATCHSTATS": 
		case "POPULATE-FF-TEAMS": case "POPULATE-FF_HOME_PLAYERPROFILE": case "POPULATE-FF_AWAY_PLAYERPROFILE": 
		case "POPULATE-FF_TEAM_LINEUP": case "POPULATE-LEADERBOARD": case "POPULATE-FF-DOUBLE_TEAMS": case "POPULATE-FF_SQUAD":
		case "POPULATE-FF-POINTS_TABLE": case "POPULATE-FF-SUBSTITUTES": case "POPULATE-FF-TEAMANDSUBSTITUTES": case "POPULATE-TODAY_TOP_PERFORMER": 

		//LT
		case "POPULATE-L3-NAMESUPER": case "POPULATE-L3-NAMESUPER_PLAYER_HOME": case "POPULATE-L3-NAMESUPER_PLAYER_AWAY":
		case "POPULATE-L3-PLAYER_TACKLE_IN_MATCH": case "POPULATE-L3-PLAYER_RAID_IN_MATCH": case "POPULATE-L3-PLAYER_ALL_ROUND_IN_MATCH":
		case "POPULATE-LT_GRAPHICS": case "POPULATE-LT-MATCHID": case "POPULATE-LT_MATCH_PROMO": case "POPULATE-L3-NAMESUPER-CARD":
		case "POPULATE-LT-SCORELINE": case "POPULATE-L3-THIS_SERIES_HOME": case "POPULATE-L3-STAFF": case "POPULATE-L3-PLAYER_LAST_FIVE_RAID_IN_MATCH":
		case "POPULATE-L3-SUPER_POINT": case "POPULATE-L3-SUB": case "POPULATE-LT-LEADERBOARD": case "POPULATE-LT_TODAY_TOP_PERFORMER":
		case "POPULATE-L3-THIS_SERIES_SUPER_RAIDS_TACKLES":
			
		//MINI
		case "POPULATE-MINI-POINTS_TABLE": case "POPULATE-MINI-AS_STANDING":
			
		//BUG
		case "POPULATE-BUGS_DB":
			switch (whatToProcess.toUpperCase()) {
			case "POPULATE-RAIDER": case "POPULATE-RAIDER_STATS": case "POPULATE-INFOBAR-IDENT_DATA": case "POPULATE-INFOBAR-H2H": case "POPULATE-INFOBAR-PB":
			case "POPULATE-INFOBAR-FREETEXT": case "POPULATE-HOME_NEXT_REVIVAL": case "POPULATE-AWAY_NEXT_REVIVAL": case "POPULATE-INFOBAR-HOME_TIME_OUT": 
			case "POPULATE-INFOBAR-AWAY_TIME_OUT": case "POPULATE-INFOBAR-HOME_DEFENDER": case "POPULATE-INFOBAR-AWAY_DEFENDER": 
				break;
			case "POPULATE-INFOBAR-IDENT": case "POPULATE-SCOREBUG":
				if(which_graphics_onscreen == "") {
					//scenes.get(0).scene_load(print_writer, session_selected_broadcaster);
				}
				break;
			case "POPULATE-BUGS_DB":
				//scenes.get(0).scene_load(print_writer, session_selected_broadcaster);
				break;
			case "POPULATE-L3-NAMESUPER": case "POPULATE-L3-NAMESUPER_PLAYER_HOME":
			case "POPULATE-L3-NAMESUPER_PLAYER_AWAY": case "POPULATE-L3-PLAYER_TACKLE_IN_MATCH": case "POPULATE-L3-PLAYER_RAID_IN_MATCH":
			case "POPULATE-L3-PLAYER_ALL_ROUND_IN_MATCH": case "POPULATE-LT_GRAPHICS": case "POPULATE-LT-MATCHID": case "POPULATE-LT_MATCH_PROMO":
			case "POPULATE-L3-NAMESUPER-CARD": case "POPULATE-LT-SCORELINE": case "POPULATE-L3-THIS_SERIES_HOME": case "POPULATE-L3-STAFF": 
			case "POPULATE-L3-PLAYER_LAST_FIVE_RAID_IN_MATCH": case "POPULATE-L3-SUPER_POINT": case "POPULATE-L3-SUB": case "POPULATE-LT_TODAY_TOP_PERFORMER":
			case "POPULATE-MINI-POINTS_TABLE": case "POPULATE-MINI-AS_STANDING": case "POPULATE-L3-THIS_SERIES_SUPER_RAIDS_TACKLES": case "POPULATE-LT-LEADERBOARD":	
				if(which_graphics_onscreen == "") {
					//scenes.get(0).scene_load(print_writer, session_selected_broadcaster);
				}
				
				if(which_graphics_onscreen != "SCOREBUG" && which_graphics_onscreen != "IDENT" && which_graphics_onscreen != "") {
					Lt_FF_WhichSide = 2;
				}else {
					Lt_FF_WhichSide = 1;
				}
				
				break;
			//FF
			case "POPULATE-FF-MATCHID": case "POPULATE-FF-SCORELINE": case "POPULATE-FF_MATCH_PROMO": case "POPULATE-FF-MATCHSTATS": 
			case "POPULATE-FF-TEAMS": case "POPULATE-FF_HOME_PLAYERPROFILE": case "POPULATE-FF_AWAY_PLAYERPROFILE":
			case "POPULATE-FF_TEAM_LINEUP": case "POPULATE-LEADERBOARD": case "POPULATE-FF-DOUBLE_TEAMS": case "POPULATE-FF_SQUAD":
			case "POPULATE-FF-POINTS_TABLE": case "POPULATE-FF-SUBSTITUTES": case "POPULATE-FF-TEAMANDSUBSTITUTES": case "POPULATE-TODAY_TOP_PERFORMER":
//				scenes.get(1).scene_load(print_writer, session_selected_broadcaster);
//				if(!which_graphics_onscreen.equalsIgnoreCase("SCOREBUG") && !which_graphics_onscreen.equalsIgnoreCase("IDENT")) {
//					this.status = "FF";
//					scenes.get(1).scene_load(print_writer, session_selected_broadcaster);
//				}else {
//					this.status = "SCOREBUG";
//				}
				break;
			default:
				scenes.get(2).setScene_path(valueToProcess.split(",")[0]);
				scenes.get(2).scene_load(print_writer, session_selected_broadcaster);
				break;
			}
			switch (whatToProcess.toUpperCase()) {
			case "POPULATE-MINI-POINTS_TABLE":
				LeagueTable league_table = null;
				data = valueToProcess;
				
				if(new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.LEAGUE_TABLE_DIRECTORY + KabaddiUtil.LEAGUETABLE_XML).exists()) {
					league_table = (LeagueTable)JAXBContext.newInstance(LeagueTable.class).createUnmarshaller().unmarshal(
							new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.LEAGUE_TABLE_DIRECTORY + KabaddiUtil.LEAGUETABLE_XML));
				}
				
				if(Lt_FF_WhichSide == 1) {
					setPositionOfLT(print_writer, whatToProcess, Lt_FF_WhichSide, 1);
				}
				
				populatePointsTableMini(print_writer, valueToProcess.split(",")[0],Integer.valueOf(valueToProcess.split(",")[1]),
						league_table.getLeagueTeams(),match,session_selected_broadcaster,kabaddiService, Lt_FF_WhichSide);
				
				processL3Preview("MINI_POINTS_TABLE", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-MINI-AS_STANDING":
				LeagueTable old_league_table = null;
				LeagueTable main_league_table = null;
				
				data = valueToProcess;
				
				if(new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.LEAGUE_TABLE_DIRECTORY + KabaddiUtil.LEAGUETABLE_XML).exists()) {
					old_league_table = (LeagueTable)JAXBContext.newInstance(LeagueTable.class).createUnmarshaller().unmarshal(
							new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.LEAGUE_TABLE_DIRECTORY + KabaddiUtil.LEAGUETABLE_XML));
					
					 main_league_table = (LeagueTable)JAXBContext.newInstance(LeagueTable.class).createUnmarshaller().unmarshal(
							new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.LEAGUE_TABLE_DIRECTORY + KabaddiUtil.LEAGUETABLE_XML));
				}
				
				List<LeagueTeam> new_league_table = null;
				new_league_table = KabaddiFunctions.PointsTableAsStanding(main_league_table.getLeagueTeams(), match, KabaddiUtil.UPKL); 
				
				if(Lt_FF_WhichSide == 1) {
					setPositionOfLT(print_writer, whatToProcess, Lt_FF_WhichSide, 1);
				}
				
				populatePointsTableStanding(print_writer, valueToProcess.split(",")[0], old_league_table.getLeagueTeams(), new_league_table, match, 
						session_selected_broadcaster, kabaddiService, Integer.valueOf(valueToProcess.split(",")[1]), Lt_FF_WhichSide);
				
				processL3Preview("MINI_AS_STANDING", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-L3-PLAYER_LAST_FIVE_RAID_IN_MATCH":
				data = valueToProcess;
				setPositionOfLT(print_writer, whatToProcess, Lt_FF_WhichSide, 1);
				
				populateLastFiveRaids(print_writer,Integer.valueOf(valueToProcess.split(",")[1]),valueToProcess.split(",")[2], kabaddiService.getAllPlayer(), match,
						session_selected_broadcaster,kabaddiService,config, Lt_FF_WhichSide);
				
				processL3Preview("PLAYER_LAST_FIVE_RAID_IN_MATCH", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-L3-SUB":
				data = valueToProcess;
				setPositionOfLT(print_writer, whatToProcess, Lt_FF_WhichSide, 0);
				
				populateSub(print_writer, Integer.valueOf(valueToProcess.split(",")[1]), Integer.valueOf(valueToProcess.split(",")[2]), 
						match, session_selected_broadcaster,kabaddiService,Lt_FF_WhichSide,config);
				
				processL3Preview("SUB", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-L3-STAFF":
				data = valueToProcess;
				lowerThird = new LowerThird("Dehighlight",0,0,0,0,0,0,null);
				HideAndShowL3rdSubStrapContainers(print_writer, Lt_FF_WhichSide);
				setPositionOfLT(print_writer, whatToProcess, Lt_FF_WhichSide, 0);
				
				for(Staff st : kabaddiService.getStaffs()) {
				  if(st.getStaffId() == Integer.valueOf(valueToProcess.split(",")[1])) {
					  populateStaff(print_writer, valueToProcess.split(",")[2], st, kabaddiService.getTeams(), match, 
							  session_selected_broadcaster, kabaddiService, Lt_FF_WhichSide, config);
				  }
				}
				processL3Preview("STAFF", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-L3-NAMESUPER-CARD":
				data = valueToProcess;
				
				lowerThird = new LowerThird("Dehighlight",0,0,0,0,0,0,null);
				
				HideAndShowL3rdSubStrapContainers(print_writer, Lt_FF_WhichSide);
				setPositionOfLT(print_writer, whatToProcess, Lt_FF_WhichSide, 0);
				
				populateNameSuperCard(print_writer, Integer.valueOf(valueToProcess.split(",")[1]), valueToProcess.split(",")[2], 
						Integer.valueOf(valueToProcess.split(",")[3]),valueToProcess.split(",")[4], match, session_selected_broadcaster,kabaddiService,Lt_FF_WhichSide,config);
				
				processL3Preview("NAMESUPER-CARD", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-LT_GRAPHICS":
				
				data = valueToProcess.substring(valueToProcess.lastIndexOf(",")+1);
				
				Map<String, Object> rowData =  KabaddiFunctions.ReadExcel(KabaddiUtil.LT_EXCEL).get(data);
				
				int cols = rowData.get("COLS") != null ? (rowData.get("COLS") instanceof Number ? ((Number) rowData.get("COLS")).intValue() : Integer.parseInt(rowData.get("COLS").toString().trim())) : 0;
		        int rows = rowData.get("ROWS") != null ? (rowData.get("ROWS") instanceof Number ? ((Number) rowData.get("ROWS")).intValue() : Integer.parseInt(rowData.get("ROWS").toString().trim())) : 0;
		       
		        String[] pos = new String[cols];
		        
		        if(cols == 2) {
		        	pos[0] = String.valueOf(102);
		        	pos[1] = String.valueOf(248);
		        }else if(cols == 3) {
		        	pos[0] = String.valueOf(25);
		        	pos[1] = String.valueOf(165);
		        	pos[2] = String.valueOf(308);
		        }else if(cols == 4) {
		        	pos[0] = String.valueOf(25);
		        	pos[1] = String.valueOf(117);
		        	pos[2] = String.valueOf(226);
		        	pos[3] = String.valueOf(326);
		        }else if(cols == 5) {
		        	pos[0] = String.valueOf(25);
		        	pos[1] = String.valueOf(104);
		        	pos[2] = String.valueOf(194);
		        	pos[3] = String.valueOf(266);
		        	pos[4] = String.valueOf(340);
		        }
		        
		        if(rows == 1) {
					lowerThird = new LowerThird("Dehighlight",rows,0,0,cols,0,0,null);
				}else {
					lowerThird = new LowerThird("Dehighlight",rows,cols,cols,0,0,0,pos);
				}
				
				
				HideAndShowL3rdSubStrapContainers(print_writer, Lt_FF_WhichSide);
				setPositionOfLT(print_writer, whatToProcess, Lt_FF_WhichSide, rows);
				
				populateLT(valueToProcess.substring(valueToProcess.lastIndexOf(",")+1),print_writer,config,Lt_FF_WhichSide);
				
				processL3Preview("LT_GRAPHICS", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-L3-NAMESUPER":
				data = valueToProcess;
				lowerThird = new LowerThird("Dehighlight",0,0,0,0,0,0,null);
				HideAndShowL3rdSubStrapContainers(print_writer, Lt_FF_WhichSide);
				setPositionOfLT(print_writer, whatToProcess, Lt_FF_WhichSide, 0);
				
				for(NameSuper ns : kabaddiService.getNameSupers()) {
					  if(ns.getNamesuperId() == Integer.valueOf(valueToProcess.split(",")[1])) {
							populateNameSuperDB(print_writer, valueToProcess.split(",")[0],ns, match, session_selected_broadcaster,Lt_FF_WhichSide);
					  }
				}
				processL3Preview("NAMESUPER_DB", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-L3-NAMESUPER_PLAYER_HOME": case "POPULATE-L3-NAMESUPER_PLAYER_AWAY":
				data = valueToProcess;
				lowerThird = new LowerThird("Dehighlight",0,0,0,0,0,0,null);
				HideAndShowL3rdSubStrapContainers(print_writer, Lt_FF_WhichSide);
				setPositionOfLT(print_writer, whatToProcess, Lt_FF_WhichSide, 0);
				
				populateNameSuperPlayer(print_writer, valueToProcess.split(",")[0],Integer.valueOf(valueToProcess.split(",")[1]), 
						valueToProcess.split(",")[2],valueToProcess.split(",")[3], kabaddiService.getAllPlayer(), match,
						session_selected_broadcaster,kabaddiService,config, Lt_FF_WhichSide);
				
				processL3Preview(whatToProcess.split("-")[2],print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-L3-THIS_SERIES_SUPER_RAIDS_TACKLES":
				data = valueToProcess;
				
				lowerThird = new LowerThird("Dehighlight",1,0,0,3,0,0,null);
				
				HideAndShowL3rdSubStrapContainers(print_writer, Lt_FF_WhichSide);
				setPositionOfLT(print_writer, whatToProcess, Lt_FF_WhichSide, 1);
				
//				TimeUnit.MILLISECONDS.sleep(1000);
				populateThisSeriesStats(print_writer, pastAndCurrMatchData,valueToProcess.split(",")[0],
						Integer.valueOf(valueToProcess.split(",")[1]), valueToProcess.split(",")[2], valueToProcess.split(",")[3], match,
						session_selected_broadcaster,kabaddiService,config, whatToProcess, Lt_FF_WhichSide);
				
				processL3Preview("THIS_SERIES_SUPER_RAIDS_TACKLES", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-L3-THIS_SERIES_HOME":
				data = valueToProcess;
				
				lowerThird = new LowerThird("Dehighlight",1,0,0,4,0,0,null);
				
				HideAndShowL3rdSubStrapContainers(print_writer, Lt_FF_WhichSide);
				setPositionOfLT(print_writer, whatToProcess, Lt_FF_WhichSide, 1);
				
//				TimeUnit.MILLISECONDS.sleep(1000);
				
				populateThisSeriesStats(print_writer, pastAndCurrMatchData,valueToProcess.split(",")[0],
						Integer.valueOf(valueToProcess.split(",")[1]), valueToProcess.split(",")[2], valueToProcess.split(",")[3], match,
						session_selected_broadcaster,kabaddiService,config, whatToProcess, Lt_FF_WhichSide);
				
				processL3Preview("PLAYER_TACKLE_IN_MATCH", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-L3-SUPER_POINT":
				data = valueToProcess;
				setPositionOfLT(print_writer, whatToProcess, Lt_FF_WhichSide, 0);
				
				populateSuperPoint(print_writer, valueToProcess.split(",")[0], Integer.valueOf(valueToProcess.split(",")[1]), valueToProcess.split(",")[2],
						valueToProcess.split(",")[3], match,session_selected_broadcaster,kabaddiService,config, Lt_FF_WhichSide);
				
				processL3Preview("SUPER_POINT", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-L3-PLAYER_TACKLE_IN_MATCH":
				data = valueToProcess;
				lowerThird = new LowerThird("Dehighlight",1,0,0,3,0,0,null);
				HideAndShowL3rdSubStrapContainers(print_writer, Lt_FF_WhichSide);
				setPositionOfLT(print_writer, whatToProcess, Lt_FF_WhichSide, 1);
				
				populatePlayerTackle(print_writer, valueToProcess.split(",")[0], Integer.valueOf(valueToProcess.split(",")[1]), valueToProcess.split(",")[2],
						valueToProcess.split(",")[3], kabaddiService.getAllPlayer(), match, session_selected_broadcaster, kabaddiService, config, Lt_FF_WhichSide);
				
				processL3Preview("PLAYER_TACKLE_IN_MATCH", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-L3-PLAYER_RAID_IN_MATCH":
				data = valueToProcess;
				lowerThird = new LowerThird("Dehighlight",1,0,0,3,0,0,null);
				HideAndShowL3rdSubStrapContainers(print_writer, Lt_FF_WhichSide);
				setPositionOfLT(print_writer, whatToProcess, Lt_FF_WhichSide, 1);
				
				populatePlayerRaid(print_writer, valueToProcess.split(",")[0], Integer.valueOf(valueToProcess.split(",")[1]), valueToProcess.split(",")[2], 
						valueToProcess.split(",")[3], kabaddiService.getAllPlayer(), match, session_selected_broadcaster, kabaddiService, config, Lt_FF_WhichSide);
				
				processL3Preview("PLAYER_RAID_IN_MATCH", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-L3-PLAYER_ALL_ROUND_IN_MATCH":
				data = valueToProcess;
				
				lowerThird = new LowerThird("Dehighlight",1,0,0,4,0,0,null);
				
				HideAndShowL3rdSubStrapContainers(print_writer, Lt_FF_WhichSide);
				setPositionOfLT(print_writer, whatToProcess, Lt_FF_WhichSide, 1);
				
//				TimeUnit.MILLISECONDS.sleep(1000);
				
				populatePlayerAllRound(print_writer, valueToProcess.split(",")[0],
						Integer.valueOf(valueToProcess.split(",")[1]), valueToProcess.split(",")[2],valueToProcess.split(",")[3], kabaddiService.getAllPlayer(), match,
						session_selected_broadcaster,kabaddiService,config, Lt_FF_WhichSide);
				
				processL3Preview("PLAYER_ALL_ROUND_IN_MATCH", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-LT-SCORELINE":
				data = valueToProcess;
				setPositionOfLT(print_writer, whatToProcess, Lt_FF_WhichSide, 1);
				
				populateLtScoreLine(print_writer,valueToProcess.split(",")[0], match, session_selected_broadcaster,kabaddiService.getVariousTexts(),Lt_FF_WhichSide);
				
				processL3Preview("LT-SCORELINE", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-LT-MATCHID":
				data = valueToProcess;
				setPositionOfLT(print_writer, whatToProcess, Lt_FF_WhichSide, 1);
				
				populateLtMatchId(print_writer,valueToProcess.split(",")[0], match, session_selected_broadcaster, kabaddiService.getVariousTexts(),Lt_FF_WhichSide);
				
				processL3Preview("LT-MATCHID", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-LT_MATCH_PROMO":
				data = valueToProcess;
				setPositionOfLT(print_writer, whatToProcess, Lt_FF_WhichSide, 1);
				
				for(Fixture fix : KabaddiFunctions.processAllFixtures(kabaddiService)) {
					if(fix.getMatchnumber() == Integer.valueOf(valueToProcess.split(",")[1])) {
						populateLTMatchPromo(print_writer, valueToProcess.split(",")[0],valueToProcess.split(",")[2], fix, match, session_selected_broadcaster, 
								kabaddiService.getGrounds(), Lt_FF_WhichSide);
					}
				}
				
				processL3Preview("LT_MATCH_PROMO", print_writer, Lt_FF_WhichSide, config, match);
				break;	
			case "POPULATE-RAIDER_STATS":
				if(scorebug.getScorebug_which_team_raid().equalsIgnoreCase(KabaddiUtil.HOME)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$PlayerStat$In_Out$Team1 START \0");
				}else if(scorebug.getScorebug_which_team_raid().equalsIgnoreCase(KabaddiUtil.AWAY)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$PlayerStat$In_Out$Team2 START \0");
				}
				scorebug.setRaider_stat_on_screen(true);
				break;
			case "POPULATE-RAIDER":
				if(Integer.valueOf(valueToProcess.split(",")[1]) == swapMatch.getHomeTeamId()) {
					scorebug.setScorebug_which_team_raid(KabaddiUtil.HOME);
				}else if(Integer.valueOf(valueToProcess.split(",")[1]) == swapMatch.getAwayTeamId()){
					scorebug.setScorebug_which_team_raid(KabaddiUtil.AWAY);
				}else {
					scorebug.setScorebug_which_team_raid("");
				}
				populateRaider(scorebug, print_writer, valueToProcess, swapMatch, kabaddiService, session_selected_broadcaster);
				
				if(scorebug.getScorebug_last_which_team_raid() != null && !scorebug.getScorebug_last_which_team_raid().isEmpty()) {
					
					if(scorebug.getScorebug_last_which_team_raid().equalsIgnoreCase(KabaddiUtil.HOME)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Raider$In_Out$Team1$RaiderInfo CONTINUE\0");
					}else if(scorebug.getScorebug_last_which_team_raid().equalsIgnoreCase(KabaddiUtil.AWAY)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Raider$In_Out$Team2$RaiderInfo CONTINUE\0");
					}
					TimeUnit.MILLISECONDS.sleep(500);
					
					if(scorebug.getScorebug_which_team_raid().equalsIgnoreCase(KabaddiUtil.HOME)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Raider$In_Out$Team1$RaiderInfo START \0");
					}else if(scorebug.getScorebug_which_team_raid().equalsIgnoreCase(KabaddiUtil.AWAY)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Raider$In_Out$Team2$RaiderInfo START \0");
					}
					scorebug.setScorebug_last_which_team_raid(scorebug.getScorebug_which_team_raid());
				}else {
					if(scorebug.getScorebug_which_team_raid().equalsIgnoreCase(KabaddiUtil.HOME)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Raider$In_Out$Team1$RaiderInfo START \0");
					}else if(scorebug.getScorebug_which_team_raid().equalsIgnoreCase(KabaddiUtil.AWAY)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Raider$In_Out$Team2$RaiderInfo START \0");
					}
					scorebug.setScorebug_last_which_team_raid(scorebug.getScorebug_which_team_raid());
				}
				
				break;
				
			case "POPULATE-INFOBAR-HOME_TIME_OUT":
				if(scorebug.isScorebug_on_screen() == true) {
					ScoreBugWhichTopStats(scorebug, print_writer, "TIME_OUT");
					
					if(scorebug.isScorebug_away_time_out_on_screen() == true) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TimeOffCourt$In_Out$Team2 CONTINUE\0");
						scorebug.setScorebug_away_time_out_on_screen(false);
					}
					else if(scorebug.isScorebug_home_time_out_on_screen() == true) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TimeOffCourt$In_Out$Team1 CONTINUE\0");
						scorebug.setScorebug_home_time_out_on_screen(false);
					}
					
					if(scorebug.isValue_is_swap() == false) {
						if(scorebug.isScorebug_home_time_out_on_screen() == false) {
							scorebug.setTime_out_player(Integer.valueOf(valueToProcess.split(",")[0]));
							populateScoreBugHomeTimeOut(false, scorebug, print_writer, swapMatch, kabaddiService,session_selected_broadcaster);
							
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TimeOffCourt$In_Out$Team1 START\0");
							scorebug.setScorebug_home_time_out_on_screen(true);
						}
					}else {
						if(scorebug.isScorebug_away_time_out_on_screen() == false) {
							scorebug.setTime_out_player(Integer.valueOf(valueToProcess.split(",")[0]));
							populateScoreBugAwayTimeOut(false, scorebug, print_writer, swapMatch, kabaddiService,session_selected_broadcaster);
							
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TimeOffCourt$In_Out$Team2 START\0");
							scorebug.setScorebug_away_time_out_on_screen(true);
						}
					}
				}
				break;
				
			case "POPULATE-INFOBAR-AWAY_TIME_OUT":
				if(scorebug.isScorebug_on_screen() == true) {
					ScoreBugWhichTopStats(scorebug, print_writer, "TIME_OUT");
					
					if(scorebug.isScorebug_away_time_out_on_screen() == true) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TimeOffCourt$In_Out$Team2 CONTINUE\0");
						scorebug.setScorebug_away_time_out_on_screen(false);
					}
					else if(scorebug.isScorebug_home_time_out_on_screen() == true) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TimeOffCourt$In_Out$Team1 CONTINUE\0");
						scorebug.setScorebug_home_time_out_on_screen(false);
					}
					
					if(scorebug.isValue_is_swap() == false) {
						if(scorebug.isScorebug_away_time_out_on_screen() == false) {
							scorebug.setTime_out_player(Integer.valueOf(valueToProcess.split(",")[0]));
							populateScoreBugAwayTimeOut(false, scorebug, print_writer, swapMatch, kabaddiService,session_selected_broadcaster);
							
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TimeOffCourt$In_Out$Team2 START\0");
							scorebug.setScorebug_away_time_out_on_screen(true);
						}
					}else {
						if(scorebug.isScorebug_home_time_out_on_screen() == false) {
							scorebug.setTime_out_player(Integer.valueOf(valueToProcess.split(",")[0]));
							populateScoreBugHomeTimeOut(false, scorebug, print_writer, swapMatch, kabaddiService,session_selected_broadcaster);
							
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TimeOffCourt$In_Out$Team1 START\0");
							scorebug.setScorebug_home_time_out_on_screen(true);
						}
					}
				}
				break;
				
			case "POPULATE-HOME_NEXT_REVIVAL":
				if(scorebug.isScorebug_on_screen() == true) {
					if(scorebug.isScorebug_home_next_revival_on_screen() == false) {
						populateScoreBugNextRevival(false, scorebug, print_writer, KabaddiUtil.HOME, swapMatch, kabaddiService.getAllPlayer(), 
								session_selected_broadcaster);
						
						if(swapMatch.getApi_Match().getHomeTeamStats().getNo_of_players_on_court() < 7) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$NextRevival$In_Out$Team1 START\0");
							scorebug.setScorebug_home_next_revival_on_screen(true);
						}
					}
					else if(scorebug.isScorebug_home_next_revival_on_screen() == true){
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$NextRevival$In_Out$Team1 CONTINUE\0");
						scorebug.setScorebug_home_next_revival_on_screen(false);
					}
				}
				break;
				
			case "POPULATE-AWAY_NEXT_REVIVAL":
				if(scorebug.isScorebug_on_screen() == true) {
					if(scorebug.isScorebug_away_next_revival_on_screen() == false) {
						populateScoreBugNextRevival(false, scorebug, print_writer, KabaddiUtil.AWAY, swapMatch, kabaddiService.getAllPlayer(), 
								session_selected_broadcaster);
						
						if(swapMatch.getApi_Match().getAwayTeamStats().getNo_of_players_on_court() < 7) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$NextRevival$In_Out$Team2 START\0");
							scorebug.setScorebug_away_next_revival_on_screen(true);
						}
					}
					else if(scorebug.isScorebug_away_next_revival_on_screen() == true){
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$NextRevival$In_Out$Team2 CONTINUE\0");
						scorebug.setScorebug_away_next_revival_on_screen(false);
					}
				}
				break;
				
			case "POPULATE-INFOBAR-IDENT_DATA":
				if(scorebug.isScorebug_ident_on_screen() == true) {
					scorebug.setIdent_section(valueToProcess.split(",")[0].toUpperCase());
					populateScoreBugIdent(false, scorebug, print_writer, 2, match,session_selected_broadcaster);
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Ident_Change START\0");
					
					TimeUnit.MILLISECONDS.sleep(2000);
					populateScoreBugIdent(false, scorebug, print_writer, 1, match,session_selected_broadcaster);
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Ident_Change SHOW 0.0\0");
					
				}
				break;
			case "POPULATE-INFOBAR-H2H":
				ScoreBugWhichTopStats(scorebug, print_writer, "H2H");
				
				if(scorebug.getScorebug_last_h2h() != null && !scorebug.getScorebug_last_h2h().isEmpty()) {
					scorebug.setScorebug_h2h(valueToProcess.split(",")[0].toUpperCase());
					populateScoreBugH2H(false, scorebug, print_writer, 2, swapMatch,session_selected_broadcaster);
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$HeadToHeadChange START\0");
					
					
					TimeUnit.MILLISECONDS.sleep(2000);
					populateScoreBugH2H(false, scorebug, print_writer, 1, swapMatch,session_selected_broadcaster);
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$HeadToHeadChange SHOW 0.0\0");
					
				}
				else {
					scorebug.setScorebug_h2h(valueToProcess.split(",")[0].toUpperCase());
					populateScoreBugH2H(false, scorebug, print_writer, 1, swapMatch,session_selected_broadcaster);
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$HeadToHead$In_Out START\0");
				}
				break;
				
			case "POPULATE-INFOBAR-HOME_DEFENDER": case "POPULATE-INFOBAR-AWAY_DEFENDER":
				
				ScoreBugWhichTopStats(scorebug, print_writer, "DEFENDER");
				
				if(scorebug.getScorebug_last_Defender() != null && !scorebug.getScorebug_last_Defender().isEmpty()) {
					if(Integer.valueOf(valueToProcess.split(",")[1]) == swapMatch.getHomeTeamId()) {
						scorebug.setScorebug_Defender(KabaddiUtil.HOME);
					}else if(Integer.valueOf(valueToProcess.split(",")[1]) == swapMatch.getAwayTeamId()) {
						scorebug.setScorebug_Defender(KabaddiUtil.AWAY);
					}
					
					if(scorebug.getScorebug_last_Defender().equalsIgnoreCase(scorebug.getScorebug_Defender())) {
						populateScoreBugDefender(false, scorebug, print_writer, Integer.valueOf(valueToProcess.split(",")[0]), 2, swapMatch, 
								kabaddiService, session_selected_broadcaster);
						
						if(scorebug.getScorebug_last_Defender().equalsIgnoreCase(KabaddiUtil.HOME)) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$DefenderChange$Team1 START\0");
						}else if(scorebug.getScorebug_last_Defender().equalsIgnoreCase(KabaddiUtil.AWAY)) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$DefenderChange$Team2 START\0");
						}
						TimeUnit.MILLISECONDS.sleep(1500);
						
						populateScoreBugDefender(false, scorebug, print_writer, Integer.valueOf(valueToProcess.split(",")[0]), 1, swapMatch, 
								kabaddiService, session_selected_broadcaster);
						
						if(scorebug.getScorebug_last_Defender().equalsIgnoreCase(KabaddiUtil.HOME)) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$DefenderChange$Team1 SHOW 0.0\0");
						}else if(scorebug.getScorebug_last_Defender().equalsIgnoreCase(KabaddiUtil.AWAY)) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$DefenderChange$Team2 SHOW 0.0\0");
						}
						
					}else {
						if(scorebug.getScorebug_last_Defender().equalsIgnoreCase(KabaddiUtil.HOME)) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$DefenderStat$In_Out$Team1 CONTINUE\0");
						}else if(scorebug.getScorebug_last_Defender().equalsIgnoreCase(KabaddiUtil.AWAY)) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$DefenderStat$In_Out$Team2 CONTINUE\0");
						}
						
						populateScoreBugDefender(false, scorebug, print_writer, Integer.valueOf(valueToProcess.split(",")[0]), 1, swapMatch, 
								kabaddiService, session_selected_broadcaster);
						
						if(scorebug.getScorebug_Defender().equalsIgnoreCase(KabaddiUtil.HOME)) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$DefenderStat$In_Out$Team1 START\0");
						}else if(scorebug.getScorebug_Defender().equalsIgnoreCase(KabaddiUtil.AWAY)) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$DefenderStat$In_Out$Team2 START\0");
						}
					}
					
				}else {
					if(Integer.valueOf(valueToProcess.split(",")[1]) == swapMatch.getHomeTeamId()) {
						scorebug.setScorebug_Defender(KabaddiUtil.HOME);
					}else if(Integer.valueOf(valueToProcess.split(",")[1]) == swapMatch.getAwayTeamId()) {
						scorebug.setScorebug_Defender(KabaddiUtil.AWAY);
					}
					
					populateScoreBugDefender(false, scorebug, print_writer, Integer.valueOf(valueToProcess.split(",")[0]), 1, swapMatch, 
							kabaddiService, session_selected_broadcaster);
					
					if(scorebug.getScorebug_Defender().equalsIgnoreCase(KabaddiUtil.HOME)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$DefenderStat$In_Out$Team1 START\0");
					}else if(scorebug.getScorebug_Defender().equalsIgnoreCase(KabaddiUtil.AWAY)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$DefenderStat$In_Out$Team2 START\0");
					}
				}
				break;
				
			case "POPULATE-INFOBAR-PB":
				ScoreBugWhichTopStats(scorebug, print_writer, "PB");
				
				if(Integer.valueOf(valueToProcess.split(",")[0]) == swapMatch.getHomeTeamId()) {
					scorebug.setScorebug_PointBreak(KabaddiUtil.HOME);
				}else if(Integer.valueOf(valueToProcess.split(",")[0]) == swapMatch.getAwayTeamId()) {
					scorebug.setScorebug_PointBreak(KabaddiUtil.AWAY);
				}
				
				if(scorebug.getScorebug_last_PointBreak() != null && !scorebug.getScorebug_last_PointBreak().isEmpty()) {
					if(scorebug.getScorebug_last_PointBreak().equalsIgnoreCase(KabaddiUtil.HOME)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TeamStat$In_Out$Team1 CONTINUE\0");
					}else if(scorebug.getScorebug_last_PointBreak().equalsIgnoreCase(KabaddiUtil.AWAY)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TeamStat$In_Out$Team2 CONTINUE\0");
					}
				}
				
				populateScoreBugPointBreak(false, scorebug, print_writer, 1, swapMatch,session_selected_broadcaster);
				
				if(scorebug.getScorebug_PointBreak().equalsIgnoreCase(KabaddiUtil.HOME)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TeamStat$In_Out$Team1 START\0");
				}else if(scorebug.getScorebug_PointBreak().equalsIgnoreCase(KabaddiUtil.AWAY)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TeamStat$In_Out$Team2 START\0");
				}
				break;
			case "POPULATE-INFOBAR-FREETEXT":
				ScoreBugWhichTopStats(scorebug, print_writer, "FREETEXT");
				
				if(scorebug.getScorebug_last_freetext() != null && !scorebug.getScorebug_last_freetext().isEmpty()) {
					scorebug.setScorebug_freetext(valueToProcess.split(",")[0]);
					populateScoreBugFreeText(false, scorebug, print_writer, 2, kabaddiService.getInfobarStats(), session_selected_broadcaster);
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$FreeTextChange START\0");
					
					TimeUnit.MILLISECONDS.sleep(2000);
					populateScoreBugFreeText(false, scorebug, print_writer, 1, kabaddiService.getInfobarStats(), session_selected_broadcaster);
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$FreeTextChange SHOW 0.0\0");
				}else {
					scorebug.setScorebug_freetext(valueToProcess.split(",")[0]);
					populateScoreBugFreeText(false, scorebug, print_writer, 1, kabaddiService.getInfobarStats(), session_selected_broadcaster);
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$FreeText$In_Out START\0");
				}
				break;
				
			case "POPULATE-INFOBAR-IDENT":
				scorebug.setIdent_section(valueToProcess.split(",")[0].toUpperCase());
				populateScoreBugIdent(false, scorebug, print_writer, 1, match,session_selected_broadcaster);
				break;
			case "POPULATE-SCOREBUG":
				populateScoreBug(false, scorebug, print_writer, valueToProcess.split(",")[0],1, swapMatch,session_selected_broadcaster);
				break;
				
			case "POPULATE-BUGS_DB":
				for(Bugs bug : kabaddiService.getBugs()) {
					if(bug.getBugId() == Integer.valueOf(valueToProcess.split(",")[1])) {
						populateBugsDb(print_writer, valueToProcess.split(",")[0], bug, session_selected_broadcaster);
					}
				}
				print_writer.println("-1 RENDERER PREVIEW SCENE*/Default/Overlays C:/Temp/Preview.tga " + "anim_Infobar$Push 1.000 Anim_Bugs$In_Out 1.000 "
						+ "Anim_Bugs$In_Out$In 1.00" + "\0");
				break;
				
			case "POPULATE-FF-MATCHID":
				populateMatchId(print_writer,valueToProcess.split(",")[0], match, session_selected_broadcaster,kabaddiService.getVariousTexts());
				processFFPreview("FF_MATCHID", print_writer, 1, config, match);
				break;
			case "POPULATE-FF-SCORELINE":
				populateFFScoreLine(print_writer,valueToProcess.split(",")[0], match, session_selected_broadcaster,kabaddiService.getVariousTexts());
				processFFPreview("FF_SCORELINE", print_writer, 1, config, match);
				break;
			case "POPULATE-FF_MATCH_PROMO":
				for(Fixture fix : KabaddiFunctions.processAllFixtures(kabaddiService)) {
					if(fix.getMatchnumber() == Integer.valueOf(valueToProcess.split(",")[1])) {
						populateFFMatchPromo(print_writer, valueToProcess.split(",")[0], valueToProcess.split(",")[2], fix, match, session_selected_broadcaster, kabaddiService.getGrounds());
					}
				}
				processFFPreview("FF_MATCH_PROMO", print_writer, 1, config, match);
				break;
			case "POPULATE-FF-MATCHSTATS":
				populateFFMatchStats(print_writer,valueToProcess.split(",")[0], match, config);
				processFFPreview("FF_MATCHSTATS", print_writer, 1, config, match);
				break;
			case "POPULATE-FF-POINTS_TABLE":
				which_side = 1;
				LeagueTable leagueTable = null;
				if(new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.LEAGUE_TABLE_DIRECTORY + KabaddiUtil.LEAGUETABLE_XML).exists()) {
					leagueTable = (LeagueTable)JAXBContext.newInstance(LeagueTable.class).createUnmarshaller().unmarshal(
							new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.LEAGUE_TABLE_DIRECTORY + KabaddiUtil.LEAGUETABLE_XML));
				}
				populatePointsTable(print_writer, valueToProcess.split(",")[0], valueToProcess.split(",")[1],leagueTable.getLeagueTeams(),match, kabaddiService, which_side);
				processFFPreview("POINTS_TABLE", print_writer, 1, config, match);
				break;
			case "POPULATE-TODAY_TOP_PERFORMER":
				populateTodayTopPerformer(print_writer,valueToProcess.split(",")[0],valueToProcess.split(",")[1], match, 
						kabaddiService, config);
				processFFPreview("LEADERBOARD", print_writer, 1, config, match);
				break;
			case "POPULATE-LEADERBOARD":
				populateLeaderBoard(print_writer,pastAndCurrMatchData,valueToProcess.split(",")[0],valueToProcess.split(",")[1], match, 
						kabaddiService, config);
				processFFPreview("LEADERBOARD", print_writer, 1, config, match);
				break;
			case "POPULATE-LT-LEADERBOARD":
				data = valueToProcess;
				setPositionOfLT(print_writer, whatToProcess, Lt_FF_WhichSide, 1);
				
				populateLtLeaderBoard(print_writer,pastAndCurrMatchData,valueToProcess.split(",")[0],valueToProcess.split(",")[1], match, 
						kabaddiService, config, Lt_FF_WhichSide);
				
				processL3Preview("LT-LEADERBOARD", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-LT_TODAY_TOP_PERFORMER":
				data = valueToProcess;
				if(which_graphics_onscreen != "SCOREBUG" && which_graphics_onscreen != "IDENT" && which_graphics_onscreen != "") {
					Lt_FF_WhichSide = 2;
				}else {
					Lt_FF_WhichSide = 1;
				}
				populateLtTodayTopPerformer(print_writer,valueToProcess.split(",")[0],valueToProcess.split(",")[1], match, 
						kabaddiService, config, Lt_FF_WhichSide);
				
				processL3Preview("LT_TODAY_TOP_PERFORMER", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-FF-TEAMS":
				populateFFTeams(print_writer,valueToProcess.split(",")[0], match, kabaddiService, config);
				processFFPreview("FF_TEAMS", print_writer, 1, config, match);
				break;
			case "POPULATE-FF-DOUBLE_TEAMS":
				populateFFDoubleTeams(print_writer,valueToProcess.split(",")[0], match, config,kabaddiService);
				processFFPreview("FF_DOUBLE_TEAMS", print_writer, 1, config, match);
				break;
			case "POPULATE-FF_HOME_PLAYERPROFILE": case "POPULATE-FF_AWAY_PLAYERPROFILE":
				data = valueToProcess;
				if(which_graphics_onscreen == "FF_HOME_PLAYERPROFILE" || which_graphics_onscreen == "FF_AWAY_PLAYERPROFILE") {
					Lt_FF_WhichSide = 2;
				}else {
					Lt_FF_WhichSide = 1;
				}
				populateFFPlayerProfile(print_writer,pastAndCurrMatchData,valueToProcess.split(",")[0], Integer.valueOf(valueToProcess.split(",")[1]), valueToProcess.split(",")[2],
						valueToProcess.split(",")[3], match, config, Lt_FF_WhichSide, kabaddiService);
				
				if(whatToProcess.equalsIgnoreCase("POPULATE-FF_HOME_PLAYERPROFILE")) {
					processFFPreview("FF_HOME_PLAYERPROFILE", print_writer, Lt_FF_WhichSide, config, match);
				}
				else if(whatToProcess.equalsIgnoreCase("POPULATE-FF_AWAY_PLAYERPROFILE")) {
					processFFPreview("FF_AWAY_PLAYERPROFILE", print_writer, Lt_FF_WhichSide, config, match);
				}
				
				break;
			case "POPULATE-FF_TEAM_LINEUP":
				data = valueToProcess;
				if(which_graphics_onscreen == "FF_TEAM_LINEUP") {
					Lt_FF_WhichSide = 2;
				}else {
					Lt_FF_WhichSide = 1;
				}
				
				if(match.getHomeTeamId() == Integer.valueOf(valueToProcess.split(",")[1])) {
					Playing_Seven = match.getHomeSquad();
					otherSquad = match.getHomeSubstitutes();
					LineUp_Team = match.getHomeTeam();
				}else if(match.getAwayTeamId() == Integer.valueOf(valueToProcess.split(",")[1])) {
					Playing_Seven = match.getAwaySquad();
					otherSquad = match.getAwaySubstitutes();
					LineUp_Team = match.getAwayTeam();
				}
				populateFFTeamLineUp(print_writer,valueToProcess.split(",")[0], match, config, Lt_FF_WhichSide, kabaddiService);
				
				processFFPreview("FF_TEAM_LINEUP", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-FF-TEAMANDSUBSTITUTES":
				data = valueToProcess;
				if(which_graphics_onscreen == "FF_SQUAD") {
					Lt_FF_WhichSide = 2;
				}else {
					Lt_FF_WhichSide = 1;
				}
				
//				if(match.getHomeTeamId() == Integer.valueOf(valueToProcess.split(",")[1])) {
//					Playing_Seven = match.getHomeSquad();
//					otherSquad = match.getHomeSubstitutes();
//					LineUp_Team = match.getHomeTeam();
//				}else if(match.getAwayTeamId() == Integer.valueOf(valueToProcess.split(",")[1])) {
//					Playing_Seven = match.getAwaySquad();
//					otherSquad = match.getAwaySubstitutes();
//					LineUp_Team = match.getAwayTeam();
//				}
				populateFFTeamAndSubstitutes(print_writer,valueToProcess.split(",")[0], match, config, Lt_FF_WhichSide, kabaddiService);
				
			//	processFFPreview("FF_SQUAD", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-FF-SUBSTITUTES":
				data = valueToProcess;
				if(which_graphics_onscreen == "FF_SQUAD") {
					Lt_FF_WhichSide = 2;
				}else {
					Lt_FF_WhichSide = 1;
				}
				
//				if(match.getHomeTeamId() == Integer.valueOf(valueToProcess.split(",")[1])) {
//					Playing_Seven = match.getHomeSquad();
//					otherSquad = match.getHomeSubstitutes();
//					LineUp_Team = match.getHomeTeam();
//				}else if(match.getAwayTeamId() == Integer.valueOf(valueToProcess.split(",")[1])) {
//					Playing_Seven = match.getAwaySquad();
//					otherSquad = match.getAwaySubstitutes();
//					LineUp_Team = match.getAwayTeam();
//				}
				populateFFSubstitutes(print_writer,valueToProcess.split(",")[0], match, config, Lt_FF_WhichSide, kabaddiService);
				
				processFFPreview("FF_SQUAD", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-FF_SQUAD":
				data = valueToProcess;
				if(which_graphics_onscreen == "FF_SQUAD") {
					Lt_FF_WhichSide = 2;
				}else {
					Lt_FF_WhichSide = 1;
				}
				if(match.getHomeTeamId() == Integer.valueOf(valueToProcess.split(",")[1])) {
					Playing_Seven = match.getHomeSquad();
					otherSquad = match.getHomeSubstitutes();
					LineUp_Team = match.getHomeTeam();
				}else if(match.getAwayTeamId() == Integer.valueOf(valueToProcess.split(",")[1])) {
					Playing_Seven = match.getAwaySquad();
					otherSquad = match.getAwaySubstitutes();
					LineUp_Team = match.getAwayTeam();
				}
				populateFFSquad(print_writer,valueToProcess.split(",")[0],Integer.valueOf(valueToProcess.split(",")[1]), match, 
						config, Lt_FF_WhichSide, kabaddiService);
				
				processFFPreview("FF_SQUAD", print_writer, Lt_FF_WhichSide, config, match);
				break;
			}
			
		//scorebug	
		case "ANIMATE-IN-SCOREBUG": case "ANIMATE-IN-IDENT": case "ANIMATE-IN-DO_N_DIE_AWAY": case "ANIMATE-IN-SUPER_TACKLE_AWAY": case "ANIMATE-IN-SUPER_RAID_AWAY":
		case "ANIMATE-IN-ALL_OUT_AWAY": case "ANIMATE-IN-DO_N_DIE_HOME": case "ANIMATE-IN-SUPER_TACKLE_HOME": case "ANIMATE-IN-SUPER_RAID_HOME": case "ANIMATE-IN-ALL_OUT_HOME":
		case "ANIMATE-IN-BONUS_ON_HOME": case "ANIMATE-IN-BONUS_ON_AWAY": case "ANIMATE-IN-SUPER_RAID_HOME_BIG": case "ANIMATE-IN-SUPER_TACKLE_HOME_BIG": 
		case "ANIMATE-IN-ALL_OUT_HOME_BIG": case "ANIMATE-IN-SUPER_RAID_AWAY_BIG": case "ANIMATE-IN-SUPER_TACKLE_AWAY_BIG": case "ANIMATE-IN-ALL_OUT_AWAY_BIG":
		//FF
		case "ANIMATE-IN-LEADERBOARD": case "ANIMATE-IN-TODAY_TOP_PERFORMER":
		case "ANIMATE-IN-FF_MATCHID": case "ANIMATE-IN-FF_SCORELINE": case "ANIMATE-IN-FF_MATCH_PROMO": case "ANIMATE-IN-FF_MATCHSTATS": 
		case "ANIMATE-IN-FF_TEAMS": case "ANIMATE-IN-FF_HOME_PLAYERPROFILE": case "ANIMATE-IN-FF_AWAY_PLAYERPROFILE": case "ANIMATE-IN-FF_TEAM_LINEUP":
		case "ANIMATE-IN-FF_DOUBLE_TEAMS": case "ANIMATE-IN-FF_SQUAD": case "ANIMATE-IN-POINTS_TABLE": case "ANIMATE-IN-FF_SUBSTITUTES":
		//LT
		case "ANIMATE-IN-NAMESUPER": case "ANIMATE-IN-NAMESUPER_PLAYER_HOME": case "ANIMATE-IN-NAMESUPER_PLAYER_AWAY":
		case "ANIMATE-IN-PLAYER_TACKLE_IN_MATCH": case "ANIMATE-IN-PLAYER_RAID_IN_MATCH": case "ANIMATE-IN-PLAYER_ALL_ROUND_IN_MATCH":
		case "ANIMATE-LT_GRAPHICS": case "ANIMATE-LT-MATCHID": case "ANIMATE-IN-LT_MATCH_PROMO": case "ANIMATE-IN-NAMESUPER_CARD":
		case "ANIMATE-LT-SCORELINE": case "ANIMATE-IN-THIS_SERIES_STATS_HOME": case "ANIMATE-IN-PLAYER_LAST_FIVE_RAID_IN_MATCH": case"ANIMATE-IN-LT-LEADERBOARD": 
		case "ANIMATE-IN-LT_TODAY_TOP_PERFORMER": case "ANIMATE-LT-STAFF": case "ANIMATE-IN-THIS_SERIES_SUPER_RAIDS_TACKLES":
		case "ANIMATE-IN-SUPER_POINT": case "ANIMATE-IN-SUPER_POINT_DIRECTORE": case "ANIMATE-IN-LT_SUB": case "CHANGE_ON_SUBS":
		//BUG
		case "ANIMATE-IN-BUGS_DB":
			
		//Mini
		case "ANIMATE-MINI-POINTS_TABLE": case "ANIMATE-MINI-AS_STANDING":
			
		//ScoreBug Push In and Out
		case "INFOBAR-OUT": case "INFOBAR-IN": case "ANIMATE-IN-TEAM_FULLNAME": case "ANIMATE-IN-TEAM_STATUS_ON_OFF":
			
		//OUT-CLEAR COMMAND
		case "CLEAR-ALL": case "ANIMATE-OUT-SCOREBUG": case "ANIMATE-OUT": 
		case "ANIMATE-OUT-SELECT_RAIDER": case "ANIMATE-OUT-SCOREBUG_STATS": case "ANIMATE-OUT-CLOCK":
			switch (whatToProcess.toUpperCase()) {
			case "INFOBAR-OUT":
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Push START\0");
				break;
			case "INFOBAR-IN":
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Push CONTINUE\0");
				break;
			case "ANIMATE-IN-IDENT":
				if(scorebug.isScorebug_on_screen() == true) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$In_Out$Ident SHOW 1.900\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Ident_To_Normal CONTINUE REVERSE\0");
				}else {
					AnimateInGraphics(print_writer, "IDENT");
				}
				which_graphics_onscreen = "IDENT";
				scorebug.setScorebug_ident_on_screen(true);
				scorebug.setScorebug_on_screen(false);
				break;
			case "ANIMATE-IN-SCOREBUG":
				if(scorebug.isScorebug_timer_on_screen() == true) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TImer SHOW 0.0\0");
				}else if(scorebug.isScorebug_timer_on_screen() == false) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TImer SHOW 0.500\0");
				}
				
				if(scorebug.isScorebug_ident_on_screen() == true) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Ident_To_Normal START\0");
//					TimeUnit.MILLISECONDS.sleep(1500);
//					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$In_Out$Normal SHOW 1.900\0");
//					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$In_Out$Ident SHOW 0.0\0");
				}else {
					AnimateInGraphics(print_writer, "SCOREBUG");
				}
				which_graphics_onscreen = "SCOREBUG";
				scorebug.setScorebug_on_screen(true);
				scorebug.setScorebug_ident_on_screen(false);
				break;
				
			case "ANIMATE-OUT-CLOCK":
				if(scorebug.isScorebug_timer_on_screen() == true) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TImer START\0");
					scorebug.setScorebug_timer_on_screen(false);
				}else if(scorebug.isScorebug_timer_on_screen() == false) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TImer CONTINUE REVERSE\0");
					scorebug.setScorebug_timer_on_screen(true);
				}
				break;
			case "ANIMATE-IN-TEAM_FULLNAME":
				if(scorebug.isScorebug_team_fullname_on_screen() == false) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Change_To_FullName START\0");
					scorebug.setScorebug_team_fullname_on_screen(true);
				}else if(scorebug.isScorebug_team_fullname_on_screen() == true) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Change_To_FullName CONTINUE REVERSE\0");
					scorebug.setScorebug_team_fullname_on_screen(false);
				}
				break;
				
			case "ANIMATE-IN-SUPER_POINT_DIRECTORE":
				if(which_graphics_onscreen.equalsIgnoreCase("SUPER_POINT")) {
					if(superDirectorOnScreen) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*SuperPointAnimation CONTINUE \0");
						superDirectorOnScreen = false;
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*SuperPointAnimation START \0");
						superDirectorOnScreen = true;
					}	
				}
				break;
				
			case "ANIMATE-IN-SUPER_RAID_HOME_BIG": case "ANIMATE-IN-SUPER_TACKLE_HOME_BIG": case "ANIMATE-IN-ALL_OUT_HOME_BIG":
			case "ANIMATE-IN-SUPER_RAID_AWAY_BIG": case "ANIMATE-IN-SUPER_TACKLE_AWAY_BIG": case "ANIMATE-IN-ALL_OUT_AWAY_BIG":
				
				if(whatToProcess.toUpperCase().contains("HOME")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_EventWipe$DataAll$Data$Logo$img_Logo*TEXTURE*IMAGE SET " + 
							logo_path + match.getHomeTeam().getTeamBadge() + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_EventWipe$DataAll$Data$Logo$img_LogoShadow*TEXTURE*IMAGE SET " + 
							logo_path + match.getHomeTeam().getTeamBadge() + "\0");
				}else if(whatToProcess.toUpperCase().contains("AWAY")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_EventWipe$DataAll$Data$Logo$img_Logo*TEXTURE*IMAGE SET " + 
							logo_path + match.getAwayTeam().getTeamBadge() + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_EventWipe$DataAll$Data$Logo$img_LogoShadow*TEXTURE*IMAGE SET " + 
							logo_path + match.getAwayTeam().getTeamBadge() + "\0");
				}
				switch (whatToProcess.toUpperCase()) {
				case "ANIMATE-IN-SUPER_RAID_HOME_BIG": case "ANIMATE-IN-SUPER_RAID_AWAY_BIG":
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_EventWipe$DataAll$Data$Teaxt$txt_TextShadow*GEOM*TEXT SET " + "SUPER RAID"+ "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_EventWipe$DataAll$Data$Teaxt$txt_Text*GEOM*TEXT SET " + "SUPER RAID"+ "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_EventWipe$DataAll$DataBgall$txt_Top*GEOM*TEXT SET " + "SUPER RAID"+ "\0");
					break;
				case "ANIMATE-IN-SUPER_TACKLE_HOME_BIG": case "ANIMATE-IN-SUPER_TACKLE_AWAY_BIG":
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_EventWipe$DataAll$Data$Teaxt$txt_TextShadow*GEOM*TEXT SET " + "SUPER TACKLE"+ "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_EventWipe$DataAll$Data$Teaxt$txt_Text*GEOM*TEXT SET " + "SUPER TACKLE"+ "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_EventWipe$DataAll$DataBgall$txt_Top*GEOM*TEXT SET " + "SUPER TACKLE"+ "\0");
					break;
				case "ANIMATE-IN-ALL_OUT_HOME_BIG": case "ANIMATE-IN-ALL_OUT_AWAY_BIG":
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_EventWipe$DataAll$Data$Teaxt$txt_TextShadow*GEOM*TEXT SET " + "ALL-OUT"+ "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_EventWipe$DataAll$Data$Teaxt$txt_Text*GEOM*TEXT SET " + "ALL-OUT"+ "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_EventWipe$DataAll$DataBgall$txt_Top*GEOM*TEXT SET " + "ALL-OUT"+ "\0");
					break;
				}
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_EventWpe START\0");
				break;
				
			case "ANIMATE-IN-DO_N_DIE_AWAY": case "ANIMATE-IN-SUPER_RAID_AWAY": case "ANIMATE-IN-SUPER_TACKLE_AWAY": case "ANIMATE-IN-ALL_OUT_AWAY":
			case "ANIMATE-IN-BONUS_ON_AWAY": case "ANIMATE-IN-DO_N_DIE_HOME": case "ANIMATE-IN-SUPER_RAID_HOME": case "ANIMATE-IN-SUPER_TACKLE_HOME": 
			case "ANIMATE-IN-ALL_OUT_HOME": case "ANIMATE-IN-BONUS_ON_HOME":
				if(scorebug.isScorebug_on_screen() == true) {
					switch (whatToProcess.toUpperCase()) {
					case "ANIMATE-IN-DO_N_DIE_AWAY":
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Animations$Right$Do_Or_Die$txt_BigPoints*GEOM*TEXT SET " + "DO-OR-DIE"+ "\0");
						break;
					case "ANIMATE-IN-SUPER_RAID_AWAY":
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Animations$Right$Big_Points$txt_BigPoints*GEOM*TEXT SET " + "SUPER RAID"+ "\0");
						break;
					case "ANIMATE-IN-SUPER_TACKLE_AWAY":
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Animations$Right$Big_Points$txt_BigPoints*GEOM*TEXT SET " + "SUPER TACKLE ON"+ "\0");
						break;
					case "ANIMATE-IN-ALL_OUT_AWAY":
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Animations$Right$Big_Points$txt_BigPoints*GEOM*TEXT SET " + "ALL-OUT"+ "\0");
						break;
					case "ANIMATE-IN-BONUS_ON_AWAY":
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Animations$Right$Big_Points$txt_BigPoints*GEOM*TEXT SET " + "BONUS ON"+ "\0");
						break;
					case "ANIMATE-IN-DO_N_DIE_HOME":
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Animations$Left$Do_Or_Die$txt_BigPoints*GEOM*TEXT SET " + "DO-OR-DIE"+ "\0");
						break;
					case "ANIMATE-IN-SUPER_RAID_HOME":
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Animations$Left$Big_Points$txt_BigPoints*GEOM*TEXT SET " + "SUPER RAID"+ "\0");
						break;
					case "ANIMATE-IN-SUPER_TACKLE_HOME":
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Animations$Left$Big_Points$txt_BigPoints*GEOM*TEXT SET " + "SUPER TACKLE ON"+ "\0");
						break;
					case "ANIMATE-IN-ALL_OUT_HOME":
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Animations$Left$Big_Points$txt_BigPoints*GEOM*TEXT SET " + "ALL-OUT"+ "\0");
						break;
					case "ANIMATE-IN-BONUS_ON_HOME": 
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Animations$Left$Big_Points$txt_BigPoints*GEOM*TEXT SET " + "BONUS ON"+ "\0");
						break;
					}
					
					switch (whatToProcess.toUpperCase()) {
					case "ANIMATE-IN-DO_N_DIE_AWAY":
						if(doOrDieOnScreen) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Right_Disruptives$Do_Or_Die CONTINUE\0");
							doOrDieOnScreen = false;
						}else {
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Right_Disruptives$Do_Or_Die START\0");
							doOrDieOnScreen = true;
						}
						break;
					case "ANIMATE-IN-SUPER_RAID_AWAY": case "ANIMATE-IN-SUPER_TACKLE_AWAY": case "ANIMATE-IN-ALL_OUT_AWAY": case "ANIMATE-IN-BONUS_ON_AWAY":
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Right_Disruptives$Big_Points START\0");
						break;
					case "ANIMATE-IN-SUPER_RAID_HOME": case "ANIMATE-IN-SUPER_TACKLE_HOME": case "ANIMATE-IN-ALL_OUT_HOME": case "ANIMATE-IN-BONUS_ON_HOME":
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Left_Disruptives$Big_Points START\0");
						break;
					case "ANIMATE-IN-DO_N_DIE_HOME":
						if(doOrDieOnScreen) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Left_Disruptives$Do_Or_Die CONTINUE\0");
							doOrDieOnScreen = false;
						}else {
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Left_Disruptives$Do_Or_Die START\0");
							doOrDieOnScreen = true;
						}
						break;
					}
				}
				break;
				
			case "ANIMATE-IN-LEADERBOARD": case "ANIMATE-IN-TODAY_TOP_PERFORMER": case "ANIMATE-IN-BUGS_DB":
			case "ANIMATE-IN-FF_MATCHID": case "ANIMATE-IN-FF_SCORELINE": case "ANIMATE-IN-FF_MATCH_PROMO": case "ANIMATE-IN-FF_MATCHSTATS": 
			case "ANIMATE-IN-FF_TEAMS": case "ANIMATE-IN-FF_HOME_PLAYERPROFILE": case "ANIMATE-IN-FF_AWAY_PLAYERPROFILE": case "ANIMATE-IN-FF_TEAM_LINEUP":
			case "ANIMATE-IN-FF_DOUBLE_TEAMS": case "ANIMATE-IN-FF_SQUAD": case "ANIMATE-IN-POINTS_TABLE": case "ANIMATE-IN-FF_SUBSTITUTES":
				if(scorebug.isScorebug_on_screen() == true && which_graphics_onscreen == "SCOREBUG") {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Push START\0");
				}
				
				switch(whatToProcess.toUpperCase()) {
				case "ANIMATE-IN-BUGS_DB":
					AnimateInGraphics(print_writer, "BUGS_DB");
					which_graphics_onscreen = "BUGS_DB";
					break;
				case "ANIMATE-IN-TODAY_TOP_PERFORMER":
					AnimateInGraphics(print_writer, "TODAY_TOP_PERFORMER");
					which_graphics_onscreen = "TODAY_TOP_PERFORMER";
					break;
				case "ANIMATE-IN-LEADERBOARD":
					AnimateInGraphics(print_writer, "LEADERBOARD");
					which_graphics_onscreen = "LEADERBOARD";
					break;
				case "ANIMATE-IN-FF_MATCHID":
					AnimateInGraphics(print_writer, "FF_MATCHID");
					which_graphics_onscreen = "FF_MATCHID";
					break;
				case "ANIMATE-IN-FF_SCORELINE":
					AnimateInGraphics(print_writer, "FF_SCORELINE");
					which_graphics_onscreen = "FF_SCORELINE";
					break;
				case "ANIMATE-IN-FF_MATCH_PROMO":
					AnimateInGraphics(print_writer, "FF_MATCH_PROMO");
					which_graphics_onscreen = "FF_MATCH_PROMO";
					break;
				case "ANIMATE-IN-FF_MATCHSTATS":
					AnimateInGraphics(print_writer, "FF_MATCHSTATS");
					which_graphics_onscreen = "FF_MATCHSTATS";
					break;
				case "ANIMATE-IN-FF_TEAMS":
					AnimateInGraphics(print_writer, "FF_TEAMS");
					which_graphics_onscreen = "FF_TEAMS";
					break;
				case "ANIMATE-IN-FF_DOUBLE_TEAMS":
					AnimateInGraphics(print_writer, "FF_DOUBLE_TEAMS");
					which_graphics_onscreen = "FF_DOUBLE_TEAMS";
					break;
				case "ANIMATE-IN-FF_HOME_PLAYERPROFILE":
					if(which_graphics_onscreen == "FF_HOME_PLAYERPROFILE" || which_graphics_onscreen == "FF_AWAY_PLAYERPROFILE") {
						populateAnimation(print_writer, match, session_selected_broadcaster, which_graphics_onscreen, "FF_HOME_PLAYERPROFILE",
								kabaddiService,config,pastAndCurrMatchData);
					}else {
						AnimateInGraphics(print_writer, "FF_HOME_PLAYERPROFILE");
					}
					which_graphics_onscreen = "FF_HOME_PLAYERPROFILE";
					break;
				case "ANIMATE-IN-FF_AWAY_PLAYERPROFILE":
					if(which_graphics_onscreen == "FF_HOME_PLAYERPROFILE" || which_graphics_onscreen == "FF_AWAY_PLAYERPROFILE") {
						populateAnimation(print_writer, match, session_selected_broadcaster, which_graphics_onscreen, "FF_AWAY_PLAYERPROFILE",
								kabaddiService,config,pastAndCurrMatchData);
					}else {
						AnimateInGraphics(print_writer, "FF_AWAY_PLAYERPROFILE");
					}
					which_graphics_onscreen = "FF_AWAY_PLAYERPROFILE";
					break;
				case "ANIMATE-IN-POINTS_TABLE":
					if(which_graphics_onscreen == "POINTS_TABLE") {
						populateAnimation(print_writer, match, session_selected_broadcaster, which_graphics_onscreen, "POINTS_TABLE",
								kabaddiService,config,pastAndCurrMatchData);
					}else {
						AnimateInGraphics(print_writer, "POINTS_TABLE");
					}
					which_graphics_onscreen = "POINTS_TABLE";
					break;
				case "ANIMATE-IN-FF_SQUAD":
					if(which_graphics_onscreen == "FF_SQUAD") {
						populateAnimation(print_writer, match, session_selected_broadcaster, which_graphics_onscreen, "FF_SQUAD",
								kabaddiService,config,pastAndCurrMatchData);
					}else {
						AnimateInGraphics(print_writer, "FF_SQUAD");
					}
					which_graphics_onscreen = "FF_SQUAD";
					break;
				case "ANIMATE-IN-FF_SUBSTITUTES":
					AnimateInGraphics(print_writer, "FF_SUBSTITUTES");
					which_graphics_onscreen = "FF_SUBSTITUTES";
					break;
				case "ANIMATE-IN-FF_TEAM_LINEUP":
					if(which_graphics_onscreen == "FF_TEAM_LINEUP") {
						populateAnimation(print_writer, match, session_selected_broadcaster, which_graphics_onscreen, "FF_TEAM_LINEUP",
								kabaddiService,config,pastAndCurrMatchData);
					}else {
						AnimateInGraphics(print_writer, "FF_TEAM_LINEUP");
					}
					which_graphics_onscreen = "FF_TEAM_LINEUP";
					break;
				}
				break;
				
			case "ANIMATE-MINI-POINTS_TABLE":
				if (which_graphics_onscreen != "SCOREBUG" && which_graphics_onscreen != "IDENT" && which_graphics_onscreen != "") {
					populateAnimation(print_writer, match, session_selected_broadcaster, which_graphics_onscreen, "MINI_POINTS_TABLE",
							kabaddiService,config,pastAndCurrMatchData);
				}else {
					AnimateInGraphics(print_writer, "MINI_POINTS_TABLE");
				}
				
				which_graphics_onscreen = "MINI_POINTS_TABLE";
				break;
			case "ANIMATE-MINI-AS_STANDING":
				if (which_graphics_onscreen != "SCOREBUG" && which_graphics_onscreen != "IDENT" && which_graphics_onscreen != "") {
					populateAnimation(print_writer, match, session_selected_broadcaster, which_graphics_onscreen, "MINI_AS_STANDING",
							kabaddiService,config,pastAndCurrMatchData);
				}else {
					AnimateInGraphics(print_writer, "MINI_AS_STANDING");
				}
				which_graphics_onscreen = "MINI_AS_STANDING";
				break;
				
			case "ANIMATE-IN-PLAYER_LAST_FIVE_RAID_IN_MATCH": case "ANIMATE-LT-STAFF": case "ANIMATE-LT-SCORELINE": case "ANIMATE-IN-NAMESUPER":
			case "ANIMATE-IN-LT_TODAY_TOP_PERFORMER": case"ANIMATE-IN-LT-LEADERBOARD": case "ANIMATE-IN-THIS_SERIES_SUPER_RAIDS_TACKLES":
			case "ANIMATE-IN-THIS_SERIES_STATS_HOME": case "ANIMATE-IN-SUPER_POINT": case "ANIMATE-IN-NAMESUPER_PLAYER_HOME":
			case "ANIMATE-IN-NAMESUPER_PLAYER_AWAY": case "ANIMATE-IN-PLAYER_TACKLE_IN_MATCH": case "ANIMATE-IN-PLAYER_RAID_IN_MATCH":
			case "ANIMATE-IN-PLAYER_ALL_ROUND_IN_MATCH": case "ANIMATE-LT_GRAPHICS": case "ANIMATE-LT-MATCHID": case "ANIMATE-IN-LT_MATCH_PROMO":
			case "ANIMATE-IN-NAMESUPER_CARD": case "ANIMATE-IN-LT_SUB":
				
				if(scorebug.isScorebug_on_screen() == true && which_graphics_onscreen == "SCOREBUG") {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Push START\0");
				}
				
				switch(whatToProcess.toUpperCase()) {
				case "ANIMATE-IN-PLAYER_LAST_FIVE_RAID_IN_MATCH":
					if (which_graphics_onscreen != "SCOREBUG" && which_graphics_onscreen != "IDENT" && which_graphics_onscreen != "") {
						populateAnimation(print_writer, match, session_selected_broadcaster, which_graphics_onscreen, "PLAYER_LAST_FIVE_RAID_IN_MATCH",
									kabaddiService,config,pastAndCurrMatchData);
					} else {
						AnimateInGraphics(print_writer, "PLAYER_LAST_FIVE_RAID_IN_MATCH");
					}
					which_graphics_onscreen = "PLAYER_LAST_FIVE_RAID_IN_MATCH";
					break;
				case "ANIMATE-LT-STAFF":
					if (which_graphics_onscreen != "SCOREBUG" && which_graphics_onscreen != "IDENT" && which_graphics_onscreen != "") {
						populateAnimation(print_writer, match, session_selected_broadcaster, which_graphics_onscreen, "STAFF",
								kabaddiService,config,pastAndCurrMatchData);
					} else {
						AnimateInGraphics(print_writer, "STAFF");
						which_graphics_onscreen = "STAFF";
					}
					which_graphics_onscreen = "STAFF";
					break;
				case "ANIMATE-LT-SCORELINE":
					if (which_graphics_onscreen != "SCOREBUG" && which_graphics_onscreen != "IDENT" && which_graphics_onscreen != "") {
						populateAnimation(print_writer, match, session_selected_broadcaster, which_graphics_onscreen, "LT-SCORELINE",
								kabaddiService,config,pastAndCurrMatchData);
					} else {
						AnimateInGraphics(print_writer, "LT-SCORELINE");
						which_graphics_onscreen = "LT-SCORELINE";
					}
					which_graphics_onscreen = "LT-SCORELINE";
					break;
				case "ANIMATE-IN-NAMESUPER":
					if (which_graphics_onscreen != "SCOREBUG" && which_graphics_onscreen != "IDENT" && which_graphics_onscreen != "") {
						populateAnimation(print_writer, match, session_selected_broadcaster, which_graphics_onscreen, "NAMESUPER_DB",
								kabaddiService,config,pastAndCurrMatchData);
					} else {
						AnimateInGraphics(print_writer, "NAMESUPER_DB");
					}
					which_graphics_onscreen = "NAMESUPER_DB";
					break;
				case "ANIMATE-IN-LT_TODAY_TOP_PERFORMER":
					if (which_graphics_onscreen != "SCOREBUG" && which_graphics_onscreen != "IDENT" && which_graphics_onscreen != "") {
						populateAnimation(print_writer, match, session_selected_broadcaster, which_graphics_onscreen, "LT_TODAY_TOP_PERFORMER",
								kabaddiService,config,pastAndCurrMatchData);
					} else {
						AnimateInGraphics(print_writer, "LT_TODAY_TOP_PERFORMER");
						which_graphics_onscreen = "LT_TODAY_TOP_PERFORMER";
					}
					which_graphics_onscreen = "LT_TODAY_TOP_PERFORMER";
					break;
				case"ANIMATE-IN-LT-LEADERBOARD":
					if (which_graphics_onscreen != "SCOREBUG" && which_graphics_onscreen != "IDENT" && which_graphics_onscreen != "") {
						populateAnimation(print_writer, match, session_selected_broadcaster, which_graphics_onscreen, "LT-LEADERBOARD",
								kabaddiService,config,pastAndCurrMatchData);
					} else {
						AnimateInGraphics(print_writer, "LT-LEADERBOARD");
					}
					which_graphics_onscreen = "LT-LEADERBOARD";
					break;
				case "ANIMATE-IN-THIS_SERIES_SUPER_RAIDS_TACKLES":
					if (which_graphics_onscreen != "SCOREBUG" && which_graphics_onscreen != "IDENT" && which_graphics_onscreen != "") {
						populateAnimation(print_writer, match, session_selected_broadcaster, which_graphics_onscreen, "THIS_SERIES_SUPER_RAIDS_TACKLES",
								kabaddiService,config,pastAndCurrMatchData);
					} else {
						AnimateInGraphics(print_writer, "THIS_SERIES_SUPER_RAIDS_TACKLES");
						which_graphics_onscreen = "THIS_SERIES_SUPER_RAIDS_TACKLES";
					}
					which_graphics_onscreen = "THIS_SERIES_SUPER_RAIDS_TACKLES";
					break;
				case "ANIMATE-IN-THIS_SERIES_STATS_HOME":
					if (which_graphics_onscreen != "SCOREBUG" && which_graphics_onscreen != "IDENT" && which_graphics_onscreen != "") {
						populateAnimation(print_writer, match, session_selected_broadcaster, which_graphics_onscreen, "THIS_SERIES_STATS_HOME",
								kabaddiService,config,pastAndCurrMatchData);
					} else {
						AnimateInGraphics(print_writer, "THIS_SERIES_STATS_HOME");
						which_graphics_onscreen = "THIS_SERIES_STATS_HOME";
					}
					which_graphics_onscreen = "THIS_SERIES_STATS_HOME";
					break;
				case "ANIMATE-IN-SUPER_POINT":
					AnimateInGraphics(print_writer, "SUPER_POINT");
					which_graphics_onscreen = "SUPER_POINT";
					break;
				case "ANIMATE-IN-NAMESUPER_PLAYER_HOME":
					if (which_graphics_onscreen != "SCOREBUG" && which_graphics_onscreen != "IDENT" && which_graphics_onscreen != "") {
						populateAnimation(print_writer, match, session_selected_broadcaster, which_graphics_onscreen, "NAMESUPER_PLAYER_HOME",
								kabaddiService,config,pastAndCurrMatchData);
					} else {
						AnimateInGraphics(print_writer, "NAMESUPER_PLAYER_HOME");
						which_graphics_onscreen = "NAMESUPER_PLAYER_HOME";
					}
					which_graphics_onscreen = "NAMESUPER_PLAYER_HOME";
					break;
				case "ANIMATE-IN-NAMESUPER_PLAYER_AWAY":
					if (which_graphics_onscreen != "SCOREBUG" && which_graphics_onscreen != "IDENT" && which_graphics_onscreen != "") {
						populateAnimation(print_writer, match, session_selected_broadcaster, which_graphics_onscreen, "NAMESUPER_PLAYER_AWAY",
								kabaddiService,config,pastAndCurrMatchData);
					} else {
						AnimateInGraphics(print_writer, "NAMESUPER_PLAYER_AWAY");
						which_graphics_onscreen = "NAMESUPER_PLAYER_AWAY";
					}
					which_graphics_onscreen = "NAMESUPER_PLAYER_AWAY";
					break;
				case "ANIMATE-IN-PLAYER_TACKLE_IN_MATCH":
					if (which_graphics_onscreen != "SCOREBUG" && which_graphics_onscreen != "IDENT" && which_graphics_onscreen != "") {
						populateAnimation(print_writer, match, session_selected_broadcaster, which_graphics_onscreen, "PLAYER_TACKLE_IN_MATCH",
								kabaddiService,config,pastAndCurrMatchData);
					} else {
						AnimateInGraphics(print_writer, "PLAYER_TACKLE_IN_MATCH");
						which_graphics_onscreen = "PLAYER_TACKLE_IN_MATCH";
					}
					which_graphics_onscreen = "PLAYER_TACKLE_IN_MATCH";
					break;
				case "ANIMATE-IN-PLAYER_RAID_IN_MATCH":
					if (which_graphics_onscreen != "SCOREBUG" && which_graphics_onscreen != "IDENT" && which_graphics_onscreen != "") {
						populateAnimation(print_writer, match, session_selected_broadcaster, which_graphics_onscreen, "PLAYER_RAID_IN_MATCH",
								kabaddiService,config,pastAndCurrMatchData);
					} else {
						AnimateInGraphics(print_writer, "PLAYER_RAID_IN_MATCH");
						which_graphics_onscreen = "PLAYER_RAID_IN_MATCH";
					}
					which_graphics_onscreen = "PLAYER_RAID_IN_MATCH";
					break;
				case "ANIMATE-IN-PLAYER_ALL_ROUND_IN_MATCH":
					if (which_graphics_onscreen != "SCOREBUG" && which_graphics_onscreen != "IDENT" && which_graphics_onscreen != "") {
						populateAnimation(print_writer, match, session_selected_broadcaster, which_graphics_onscreen, "PLAYER_ALL_ROUND_IN_MATCH",
								kabaddiService,config,pastAndCurrMatchData);
					} else {
						AnimateInGraphics(print_writer, "PLAYER_ALL_ROUND_IN_MATCH");
						which_graphics_onscreen = "PLAYER_ALL_ROUND_IN_MATCH";
					}
					which_graphics_onscreen = "PLAYER_ALL_ROUND_IN_MATCH";
					break;
				case "ANIMATE-LT_GRAPHICS":
					if (which_graphics_onscreen != "SCOREBUG" && which_graphics_onscreen != "IDENT" && which_graphics_onscreen != "") {
						populateAnimation(print_writer, match, session_selected_broadcaster, which_graphics_onscreen, "LT_GRAPHICS",
								kabaddiService,config,pastAndCurrMatchData);
					} else {
						AnimateInGraphics(print_writer, "LT_GRAPHICS");
						which_graphics_onscreen = "LT_GRAPHICS";
					}
					which_graphics_onscreen = "LT_GRAPHICS";
					break;
				case "ANIMATE-LT-MATCHID":
					if (which_graphics_onscreen != "SCOREBUG" && which_graphics_onscreen != "IDENT" && which_graphics_onscreen != "") {
//						populateAnimation(print_writer, match, session_selected_broadcaster, which_graphics_onscreen, "LT-MATCHID",
//								kabaddiService,config,pastAndCurrMatchData);
					} else {
						AnimateInGraphics(print_writer, "LT-MATCHID");
					}
					which_graphics_onscreen = "LT-MATCHID";
					break;
				case "ANIMATE-IN-LT_MATCH_PROMO":
					if (which_graphics_onscreen != "SCOREBUG" && which_graphics_onscreen != "IDENT" && which_graphics_onscreen != "") {
						populateAnimation(print_writer, match, session_selected_broadcaster, which_graphics_onscreen, "LT_MATCH_PROMO",
								kabaddiService,config,pastAndCurrMatchData);
					} else {
						AnimateInGraphics(print_writer, "LT_MATCH_PROMO");
						which_graphics_onscreen = "LT_MATCH_PROMO";
					}
					which_graphics_onscreen = "LT_MATCH_PROMO";
					break;
				case "ANIMATE-IN-NAMESUPER_CARD":
					if (which_graphics_onscreen != "SCOREBUG" && which_graphics_onscreen != "IDENT" && which_graphics_onscreen != "") {
						populateAnimation(print_writer, match, session_selected_broadcaster, which_graphics_onscreen, "NAMESUPER_CARD",
								kabaddiService,config,pastAndCurrMatchData);
					} else {
						AnimateInGraphics(print_writer, "NAMESUPER_CARD");
					}
					which_graphics_onscreen = "NAMESUPER_CARD";
					break;
				case "ANIMATE-IN-LT_SUB":
					AnimateInGraphics(print_writer, "LT_SUB");
					which_graphics_onscreen = "LT_SUB";
					break;
				}
				break;
			
			case "CHANGE_ON_SUBS":
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_SubstituteChange START\0");
				which_graphics_onscreen = "LT_SUB";
				break;
				
			case "CLEAR-ALL":
				ClearAll(print_writer);
				
				scorebug.setScorebug_h2h("");
				scorebug.setScorebug_last_h2h("");
				scorebug.setScorebug_freetext("");
				scorebug.setScorebug_last_freetext("");
				scorebug.setScorebug_PointBreak("");
				
				scorebug.setScorebug_home_next_revival_on_screen(false);
				scorebug.setScorebug_away_next_revival_on_screen(false);

				which_graphics_onscreen = "";
				scorebug.setScorebug_on_screen(false);
				which_side = 0;
				Lt_FF_WhichSide = 1;
				break;
				
			case "ANIMATE-OUT-SCOREBUG":
				if (scorebug.isScorebug_on_screen() == true && which_graphics_onscreen == "SCOREBUG") {
					scorebug.setScorebug_on_screen(false);
					AnimateOutGraphics(print_writer, "SCOREBUG");
				}else if(scorebug.isScorebug_ident_on_screen() == true && which_graphics_onscreen == "IDENT") {
					AnimateOutGraphics(print_writer, "IDENT");
				}
				TimeUnit.MILLISECONDS.sleep(1000);
				AnimateInGraphics(print_writer, "RESET_OVERLAY");
				scorebug.setScorebug_ident_on_screen(false);
				which_graphics_onscreen = "";
				break;
				
			case "ANIMATE-OUT-SELECT_RAIDER":
				if(scorebug.isRaider_stat_on_screen() == true) {
					if(scorebug.getScorebug_which_team_raid().equalsIgnoreCase(KabaddiUtil.HOME)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$PlayerStat$In_Out$Team1 CONTINUE\0");
					}else if(scorebug.getScorebug_which_team_raid().equalsIgnoreCase(KabaddiUtil.AWAY)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$PlayerStat$In_Out$Team2 CONTINUE\0");
					}
					scorebug.setRaider_stat_on_screen(false);
					TimeUnit.MILLISECONDS.sleep(500);
				}
				if(scorebug.getScorebug_last_which_team_raid() != null && !scorebug.getScorebug_last_which_team_raid().isEmpty()) {
					if(scorebug.getScorebug_which_team_raid().equalsIgnoreCase(KabaddiUtil.HOME)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Raider$In_Out$Team1$RaiderInfo CONTINUE\0");
					}else if(scorebug.getScorebug_which_team_raid().equalsIgnoreCase(KabaddiUtil.AWAY)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Raider$In_Out$Team2$RaiderInfo CONTINUE\0");
					}
					scorebug.setScorebug_last_which_team_raid("");
					scorebug.setScorebug_which_team_raid("");
				}
				break;
					
			case "ANIMATE-OUT-SCOREBUG_STATS":
				if(scorebug.getScorebug_h2h() != null && !scorebug.getScorebug_h2h().isEmpty()) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$HeadToHead$In_Out CONTINUE\0");
				}
				else if(scorebug.getScorebug_PointBreak() != null && !scorebug.getScorebug_PointBreak().isEmpty()) {
					if(scorebug.getScorebug_PointBreak().equalsIgnoreCase(KabaddiUtil.HOME)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TeamStat$In_Out$Team1 CONTINUE\0");
					}else if(scorebug.getScorebug_PointBreak().equalsIgnoreCase(KabaddiUtil.AWAY)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TeamStat$In_Out$Team2 CONTINUE\0");
					}
				}else if(scorebug.getScorebug_freetext() != null && !scorebug.getScorebug_freetext().isEmpty()) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$FreeText$In_Out CONTINUE\0");
				}
				else if(scorebug.getScorebug_Defender() != null && !scorebug.getScorebug_Defender().isEmpty()) {
					if(scorebug.getScorebug_Defender().equalsIgnoreCase(KabaddiUtil.HOME)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$DefenderStat$In_Out$Team1 CONTINUE\0");
					}else if(scorebug.getScorebug_Defender().equalsIgnoreCase(KabaddiUtil.AWAY)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$DefenderStat$In_Out$Team2 CONTINUE\0");
					}
				}
				else if(scorebug.isScorebug_home_time_out_on_screen() == true){
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TimeOffCourt$In_Out$Team1 CONTINUE\0");
					scorebug.setScorebug_home_time_out_on_screen(false);
					scorebug.setTime_out_player(0);
					scorebug.setScorebug_Time_out_Start(KabaddiUtil.PAUSE);
					print_writer.println("-1 CLOCK3 STOP\0");
				}
				else if(scorebug.isScorebug_away_time_out_on_screen() == true){
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TimeOffCourt$In_Out$Team2 CONTINUE\0");
					scorebug.setScorebug_away_time_out_on_screen(false);
					scorebug.setTime_out_player(0);
					scorebug.setScorebug_Time_out_Start(KabaddiUtil.PAUSE);
					print_writer.println("-1 CLOCK4 STOP\0");
				}
				else if(scorebug.isRaider_stat_on_screen() == true) {
					if(scorebug.getScorebug_which_team_raid().equalsIgnoreCase(KabaddiUtil.HOME)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$PlayerStat$In_Out$Team1 CONTINUE\0");
					}else if(scorebug.getScorebug_which_team_raid().equalsIgnoreCase(KabaddiUtil.AWAY)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$PlayerStat$In_Out$Team2 CONTINUE\0");
					}
					scorebug.setRaider_stat_on_screen(false);
				}
				
				scorebug.setScorebug_h2h("");
				scorebug.setScorebug_last_h2h("");
				scorebug.setScorebug_freetext("");
				scorebug.setScorebug_last_freetext("");
				scorebug.setScorebug_PointBreak("");
				scorebug.setScorebug_Defender("");
				scorebug.setScorebug_last_Defender("");
				break;
			case "ANIMATE-OUT":
				switch (which_graphics_onscreen) {
				case "LEADERBOARD": case "TODAY_TOP_PERFORMER":
				case "FF_MATCHID": case "FF_SCORELINE": case "FF_MATCH_PROMO": case "FF_MATCHSTATS": case "FF_TEAMS": case "FF_HOME_PLAYERPROFILE":
				case "FF_AWAY_PLAYERPROFILE": case "FF_TEAM_LINEUP": case "FF_DOUBLE_TEAMS": case "FF_SQUAD": case "POINTS_TABLE": case "FF_SUBSTITUTES":
				case "BUGS_DB":
					AnimateOutGraphics(print_writer, which_graphics_onscreen);
					if(scorebug.isScorebug_on_screen() == true && which_graphics_onscreen != "SCOREBUG") {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Push CONTINUE\0");
						which_graphics_onscreen = "SCOREBUG";
					}else {
						which_graphics_onscreen = "";
					}
					break;
					
				case "MINI_POINTS_TABLE": case "MINI_AS_STANDING":
					AnimateOutGraphics(print_writer, which_graphics_onscreen);
					if(scorebug.isScorebug_on_screen() == true) {
						which_graphics_onscreen = "SCOREBUG";
					}else {
						which_graphics_onscreen = "";
					}
					break;
				
				case "NAMESUPER_DB": case "STAFF": case "THIS_SERIES_STATS_HOME": case "NAMESUPER_PLAYER_HOME": case "NAMESUPER_PLAYER_AWAY":
				case "PLAYER_TACKLE_IN_MATCH": case "PLAYER_RAID_IN_MATCH": case "PLAYER_ALL_ROUND_IN_MATCH": case "LT_GRAPHICS":
				case "LT_MATCH_PROMO": case "LT-MATCHID": case "NAMESUPER_CARD": case "LT-SCORELINE": case "PLAYER_LAST_FIVE_RAID_IN_MATCH": 
				case "LT-LEADERBOARD": case "SUPER_POINT": case "LT_TODAY_TOP_PERFORMER": case "THIS_SERIES_SUPER_RAIDS_TACKLES": case "LT_SUB":
					AnimateOutGraphics(print_writer, which_graphics_onscreen);
					if(scorebug.isScorebug_on_screen() == true) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Push CONTINUE\0");
						which_graphics_onscreen = "SCOREBUG";
					}else {
						which_graphics_onscreen = "";
					}
					
					TimeUnit.MILLISECONDS.sleep(1000);
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LeaderBoard SHOW 0.0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Substitute SHOW 0.0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_SubstituteChange SHOW 0.0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Last_5_Raids SHOW 0.0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Lower_Third SHOW 0.0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LT_Ident SHOW 0.0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Lt_SuperPoints SHOW 0.0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*SuperPointAnimation SHOW 0.0\0");	
					break;
				}
				break;
			}
			break;
		}
		return null;
	}

	public void ClearAll(PrintWriter print_writer) throws InterruptedException {
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar SHOW 0.0\0");
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LT_Ident SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Lt_IdentChange SHOW 0.0\0");
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Lower_Third SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_LtChange SHOW 0.0\0");
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Last_5_Raids SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Last_5_RaidsChange SHOW 0.0\0");
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LeaderBoard SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LeaderBoardChange SHOW 0.0\0");
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Substitute SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_SubstituteChange SHOW 0.0\0");
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Bugs SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Mini SHOW 0.0\0");
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Lt_SuperPoints SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*SuperPointAnimation SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*SuperPointsLoop SHOW 0.0\0");
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_EventWpe SHOW 0.0\0");
		
		print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Reset SHOW 0.0\0");
		print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out SHOW 0.0\0");

	}
	
	public void AnimateInGraphics(PrintWriter print_writer, String whichGraphic) throws InterruptedException {

		switch (whichGraphic) {
		case "RESET_OVERLAY":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar SHOW 0.0\0");
			break;
		case "IDENT":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$In_Out$Ident START\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Loop START\0");
			break;
		case "SCOREBUG":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$In_Out$Normal START\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Loop START\0");
			break;
		case "BUGS_DB":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Bugs$In_Out START\0");
			break;
		case "MINI_POINTS_TABLE": case "MINI_AS_STANDING":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Mini$InOut START\0");
			break;
		case "FF_HOME_PLAYERPROFILE": case "FF_AWAY_PLAYERPROFILE": case "FF_TEAM_LINEUP":
			if(audioenabled == "TRUE") {
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Audio$In START\0");
			}
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$Essentials START\0");
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$BottomHeader START\0");
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$SubHeader START\0");
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$BG_Logo START\0");
			switch (whichGraphic) {
			case "FF_HOME_PLAYERPROFILE": case "FF_AWAY_PLAYERPROFILE":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$Main$PlayerProfile START\0");
				break;
			case "FF_TEAM_LINEUP":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$Main$Formation START\0");
				break;
			}
//			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Loop START\0");
			break;
		case "FF_MATCHID": case "FF_SCORELINE": case "FF_MATCH_PROMO": case "FF_MATCHSTATS": case "FF_TEAMS": case "LEADERBOARD":  case "TODAY_TOP_PERFORMER":
		case "FF_DOUBLE_TEAMS": case "FF_SQUAD": case "POINTS_TABLE": case "FF_SUBSTITUTES":
			if(audioenabled == "TRUE") {
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Audio$In START\0");
			}
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$Essentials START\0");
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$BottomHeader START\0");
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$SubHeader START\0");
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$BG_Logo START\0");
			switch (whichGraphic) {
			case "POINTS_TABLE":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$Main$In_Out$Standings START\0");
				break;
			case "FF_DOUBLE_TEAMS":  
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$Main$In_Out$Playing7 START\0");
				break;
			case "FF_SUBSTITUTES": 
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$Main$In_Out$Squad_Individual START\0");
				break;
			case "FF_SQUAD":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$Main$In_Out$Squad_Individual START\0");
				break;
				
			case "LEADERBOARD": case "TODAY_TOP_PERFORMER":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$Main$In_Out$Leaderboard START\0");
			case "FF_TEAMS":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$Main$In_Out$Teams START\0");
				break;
			case "FF_MATCHSTATS":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$Main$In_Out$GlobalStats START\0");
				break;
			case "FF_MATCHID": case "FF_SCORELINE": case "FF_MATCH_PROMO":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$Main$In_Out$MatchID START\0");
				break;
//			case "FF_SQUAD":
//				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$Main$In_Out$Squads START\0");
//				break;
			
			}
//			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Loop START\0");
			break;
		case "LT-LEADERBOARD": case "LT_TODAY_TOP_PERFORMER":
			if(audioenabled == "TRUE") {
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Audio$In START\0");
			}
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LeaderBoard START\0");
			break;
		case "LT_SUB":
			if(audioenabled == "TRUE") {
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Audio$In START\0");
			}
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Substitute START\0");
			break;
		case "PLAYER_LAST_FIVE_RAID_IN_MATCH":
			if(audioenabled == "TRUE") {
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Audio$In START\0");
			}
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Last_5_Raids START\0");
			break;
		case "NAMESUPER_DB": case "NAMESUPER_PLAYER_HOME": case "NAMESUPER_PLAYER_AWAY": case "NAMESUPER_CARD": case "STAFF":
		case "PLAYER_TACKLE_IN_MATCH": case "PLAYER_RAID_IN_MATCH": case "PLAYER_ALL_ROUND_IN_MATCH": case "LT_GRAPHICS": 
		case "THIS_SERIES_STATS_HOME": case "THIS_SERIES_SUPER_RAIDS_TACKLES":
			if(audioenabled == "TRUE") {
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Audio$In START\0");
			}
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Lower_Third$Essentials START\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Lower_Third$Subline START\0");
			break;
		case "LT-MATCHID": case "LT_MATCH_PROMO": case "LT-SCORELINE":
			if(audioenabled == "TRUE") {
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Audio$In START\0");
			}
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LT_Ident START\0");
			break;	
		 case "SUPER_POINT":
			 if(audioenabled == "TRUE") {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Audio$In START\0");
				}
			 print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Lt_SuperPoints START\0");
			 superDirectorOnScreen = false;
			 break;
		}
	}
	public void AnimateOutGraphics(PrintWriter print_writer, String whichGraphic) throws InterruptedException {
		switch (whichGraphic.toUpperCase()) {
		case "IDENT":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$In_Out$Ident CONTINUE\0");
			break;
		case "SCOREBUG":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$In_Out$Normal CONTINUE\0");
			break;
		case "BUGS_DB":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Bugs$In_Out CONTINUE\0");
			TimeUnit.MILLISECONDS.sleep(500);
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Bugs SHOW 0.0\0");
			break;
		case "MINI_POINTS_TABLE": case "MINI_AS_STANDING":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Mini$InOut CONTINUE\0");
			TimeUnit.MILLISECONDS.sleep(500);
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Mini SHOW 0.0\0");
			break;
		case "FF_HOME_PLAYERPROFILE": case "FF_AWAY_PLAYERPROFILE": case "FF_TEAM_LINEUP":
			switch (whichGraphic) {
			case "FF_TEAM_LINEUP":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$Main$In_Out$Formation CONTINUE\0");
				break;
			case "FF_HOME_PLAYERPROFILE": case "FF_AWAY_PLAYERPROFILE":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$Main$In_Out$PlayerProfile CONTINUE\0");
				break;
			}
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$Essentials CONTINUE\0");
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$BottomHeader CONTINUE\0");
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$SubHeader CONTINUE\0");
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$BG_Logo CONTINUE\0");
			TimeUnit.MILLISECONDS.sleep(1000);
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out SHOW 0.0\0");
			break;
			
		case "FF_MATCHID": case "FF_SCORELINE": case "FF_MATCH_PROMO": case "FF_MATCHSTATS":
		case "FF_TEAMS": case "LEADERBOARD": case "FF_DOUBLE_TEAMS": case "FF_SQUAD": case "POINTS_TABLE": case "FF_SUBSTITUTES": case "TODAY_TOP_PERFORMER":
			switch (whichGraphic) {
			case "POINTS_TABLE":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$Main$In_Out$Standings CONTINUE\0");
				break;
			case "FF_DOUBLE_TEAMS": 
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$Main$In_Out$Playing7 CONTINUE\0");
				break;
			 case "FF_SUBSTITUTES": 
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$Main$In_Out$Squad_Individual CONTINUE\0");
				break;
			case "FF_SQUAD":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$Main$In_Out$Squad_Individual CONTINUE\0");
				break;	
			case "LEADERBOARD": case "TODAY_TOP_PERFORMER":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$Main$In_Out$Leaderboard CONTINUE\0");
				break;
			case "FF_TEAMS":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$Main$In_Out$Teams CONTINUE\0");
				break;
			case "FF_MATCHSTATS":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$Main$In_Out$GlobalStats CONTINUE\0");
				break;
			case "FF_MATCHID": case "FF_SCORELINE": case "FF_MATCH_PROMO":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$Main$In_Out$MatchID CONTINUE\0");
				break;
			}
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$Essentials CONTINUE\0");
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$BottomHeader CONTINUE\0");
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$SubHeader CONTINUE\0");
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out$BG_Logo CONTINUE\0");
			TimeUnit.MILLISECONDS.sleep(1000);
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$In_Out SHOW 0.0\0");
			//print_writer.println("-1 RENDERER*STAGE*DIRECTOR*anim_Fullframes$In_Out$Header START\0");
			break;
		case "LT-LEADERBOARD": case "LT_TODAY_TOP_PERFORMER":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LeaderBoard CONTINUE\0");
			break;
		case "LT_SUB":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Substitute CONTINUE\0");
			break;
		case "PLAYER_LAST_FIVE_RAID_IN_MATCH": 
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Last_5_Raids CONTINUE\0");
			break;	
		case "NAMESUPER_DB": case "NAMESUPER_PLAYER_HOME": case "NAMESUPER_PLAYER_AWAY": case "PLAYER_TACKLE_IN_MATCH":
		case "PLAYER_RAID_IN_MATCH": case "PLAYER_ALL_ROUND_IN_MATCH":  case "LT_GRAPHICS": case "NAMESUPER_CARD":
		case "THIS_SERIES_STATS_HOME": case "STAFF": case "THIS_SERIES_SUPER_RAIDS_TACKLES":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Lower_Third$Essentials CONTINUE\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Lower_Third$Subline CONTINUE\0");
			break;
		case "LT-MATCHID": case "LT_MATCH_PROMO": case "LT-SCORELINE":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LT_Ident CONTINUE\0");
			break;	
		case "SUPER_POINT":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Lt_SuperPoints CONTINUE\0");
			if(superDirectorOnScreen) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*SuperPointAnimation CONTINUE \0");
				superDirectorOnScreen = false;
			}
			break;
		}
	}
		
	public void ScoreBugWhichTopStats(ScoreBug scorebug, PrintWriter print_writer, String whichGraphic) throws InterruptedException {
		switch (whichGraphic.toUpperCase()) {
		case "H2H":
			if(scorebug.getScorebug_PointBreak() != null && !scorebug.getScorebug_PointBreak().isEmpty()) {
				if(scorebug.getScorebug_PointBreak().equalsIgnoreCase(KabaddiUtil.HOME)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TeamStat$In_Out$Team1 CONTINUE\0");
				}else if(scorebug.getScorebug_PointBreak().equalsIgnoreCase(KabaddiUtil.AWAY)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TeamStat$In_Out$Team2 CONTINUE\0");
				}
			}
			else if(scorebug.getScorebug_freetext() != null && !scorebug.getScorebug_freetext().isEmpty()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$FreeText$In_Out CONTINUE\0");
			}
			else if(scorebug.getScorebug_Defender() != null && !scorebug.getScorebug_Defender().isEmpty()) {
				if(scorebug.getScorebug_Defender().equalsIgnoreCase(KabaddiUtil.HOME)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$DefenderStat$In_Out$Team1 CONTINUE\0");
				}else if(scorebug.getScorebug_Defender().equalsIgnoreCase(KabaddiUtil.AWAY)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$DefenderStat$In_Out$Team2 CONTINUE\0");
				}
			}
			else if(scorebug.isScorebug_home_time_out_on_screen() == true){
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TimeOffCourt$In_Out$Team1 CONTINUE\0");
				scorebug.setScorebug_home_time_out_on_screen(false);
				scorebug.setTime_out_player(0);
				scorebug.setScorebug_Time_out_Start(KabaddiUtil.PAUSE);
				print_writer.println("-1 CLOCK3 STOP\0");
			}
			else if(scorebug.isScorebug_away_time_out_on_screen() == true){
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TimeOffCourt$In_Out$Team2 CONTINUE\0");
				scorebug.setScorebug_away_time_out_on_screen(false);
				scorebug.setTime_out_player(0);
				scorebug.setScorebug_Time_out_Start(KabaddiUtil.PAUSE);
				print_writer.println("-1 CLOCK4 STOP\0");
			}
			scorebug.setScorebug_freetext("");
			scorebug.setScorebug_last_freetext("");
			scorebug.setScorebug_PointBreak("");
			scorebug.setScorebug_Defender("");
			scorebug.setScorebug_last_Defender("");
			break;
		case "PB":
			if(scorebug.getScorebug_h2h() != null && !scorebug.getScorebug_h2h().isEmpty()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$HeadToHead$In_Out CONTINUE\0");
			}
			else if(scorebug.getScorebug_freetext() != null && !scorebug.getScorebug_freetext().isEmpty()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$FreeText$In_Out CONTINUE\0");
			}
			else if(scorebug.getScorebug_Defender() != null && !scorebug.getScorebug_Defender().isEmpty()) {
				if(scorebug.getScorebug_Defender().equalsIgnoreCase(KabaddiUtil.HOME)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$DefenderStat$In_Out$Team1 CONTINUE\0");
				}else if(scorebug.getScorebug_Defender().equalsIgnoreCase(KabaddiUtil.AWAY)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$DefenderStat$In_Out$Team2 CONTINUE\0");
				}
			}
			else if(scorebug.isScorebug_home_time_out_on_screen() == true){
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TimeOffCourt$In_Out$Team1 CONTINUE\0");
				scorebug.setScorebug_home_time_out_on_screen(false);
				scorebug.setTime_out_player(0);
				scorebug.setScorebug_Time_out_Start(KabaddiUtil.PAUSE);
				print_writer.println("-1 CLOCK3 STOP\0");
			}
			else if(scorebug.isScorebug_away_time_out_on_screen() == true){
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TimeOffCourt$In_Out$Team2 CONTINUE\0");
				scorebug.setScorebug_away_time_out_on_screen(false);
				scorebug.setTime_out_player(0);
				scorebug.setScorebug_Time_out_Start(KabaddiUtil.PAUSE);
				print_writer.println("-1 CLOCK4 STOP\0");
			}
			scorebug.setScorebug_h2h("");
			scorebug.setScorebug_last_h2h("");
			scorebug.setScorebug_freetext("");
			scorebug.setScorebug_last_freetext("");
			scorebug.setScorebug_Defender("");
			scorebug.setScorebug_last_Defender("");
			break;
		case "FREETEXT":
			if(scorebug.getScorebug_h2h() != null && !scorebug.getScorebug_h2h().isEmpty()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$HeadToHead$In_Out CONTINUE\0");
			}
			else if(scorebug.getScorebug_PointBreak() != null && !scorebug.getScorebug_PointBreak().isEmpty()) {
				if(scorebug.getScorebug_PointBreak().equalsIgnoreCase(KabaddiUtil.HOME)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TeamStat$In_Out$Team1 CONTINUE\0");
				}else if(scorebug.getScorebug_PointBreak().equalsIgnoreCase(KabaddiUtil.AWAY)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TeamStat$In_Out$Team2 CONTINUE\0");
				}
			}
			else if(scorebug.getScorebug_Defender() != null && !scorebug.getScorebug_Defender().isEmpty()) {
				if(scorebug.getScorebug_Defender().equalsIgnoreCase(KabaddiUtil.HOME)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$DefenderStat$In_Out$Team1 CONTINUE\0");
				}else if(scorebug.getScorebug_Defender().equalsIgnoreCase(KabaddiUtil.AWAY)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$DefenderStat$In_Out$Team2 CONTINUE\0");
				}
			}
			else if(scorebug.isScorebug_home_time_out_on_screen() == true){
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TimeOffCourt$In_Out$Team1 CONTINUE\0");
				scorebug.setScorebug_home_time_out_on_screen(false);
				scorebug.setTime_out_player(0);
				scorebug.setScorebug_Time_out_Start(KabaddiUtil.PAUSE);
				print_writer.println("-1 CLOCK3 STOP\0");
			}
			else if(scorebug.isScorebug_away_time_out_on_screen() == true){
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TimeOffCourt$In_Out$Team2 CONTINUE\0");
				scorebug.setScorebug_away_time_out_on_screen(false);
				scorebug.setTime_out_player(0);
				scorebug.setScorebug_Time_out_Start(KabaddiUtil.PAUSE);
				print_writer.println("-1 CLOCK4 STOP\0");
			}
			scorebug.setScorebug_h2h("");
			scorebug.setScorebug_last_h2h("");
			scorebug.setScorebug_PointBreak("");
			scorebug.setScorebug_Defender("");
			scorebug.setScorebug_last_Defender("");
			break;
		case "DEFENDER":
			if(scorebug.getScorebug_h2h() != null && !scorebug.getScorebug_h2h().isEmpty()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$HeadToHead$In_Out CONTINUE\0");
			}
			else if(scorebug.getScorebug_PointBreak() != null && !scorebug.getScorebug_PointBreak().isEmpty()) {
				if(scorebug.getScorebug_PointBreak().equalsIgnoreCase(KabaddiUtil.HOME)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TeamStat$In_Out$Team1 CONTINUE\0");
				}else if(scorebug.getScorebug_PointBreak().equalsIgnoreCase(KabaddiUtil.AWAY)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TeamStat$In_Out$Team2 CONTINUE\0");
				}
			}
			else if(scorebug.getScorebug_freetext() != null && !scorebug.getScorebug_freetext().isEmpty()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$FreeText$In_Out CONTINUE\0");
			}
			else if(scorebug.isScorebug_home_time_out_on_screen() == true){
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TimeOffCourt$In_Out$Team1 CONTINUE\0");
				scorebug.setScorebug_home_time_out_on_screen(false);
				scorebug.setTime_out_player(0);
				scorebug.setScorebug_Time_out_Start(KabaddiUtil.PAUSE);
				print_writer.println("-1 CLOCK3 STOP\0");
			}
			else if(scorebug.isScorebug_away_time_out_on_screen() == true){
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TimeOffCourt$In_Out$Team2 CONTINUE\0");
				scorebug.setScorebug_away_time_out_on_screen(false);
				scorebug.setTime_out_player(0);
				scorebug.setScorebug_Time_out_Start(KabaddiUtil.PAUSE);
				print_writer.println("-1 CLOCK4 STOP\0");
			}
			scorebug.setScorebug_h2h("");
			scorebug.setScorebug_last_h2h("");
			scorebug.setScorebug_PointBreak("");
			scorebug.setScorebug_freetext("");
			scorebug.setScorebug_last_freetext("");
			break;
		case "TIME_OUT":
			if(scorebug.getScorebug_h2h() != null && !scorebug.getScorebug_h2h().isEmpty()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$HeadToHead$In_Out CONTINUE\0");
			}
			else if(scorebug.getScorebug_PointBreak() != null && !scorebug.getScorebug_PointBreak().isEmpty()) {
				if(scorebug.getScorebug_PointBreak().equalsIgnoreCase(KabaddiUtil.HOME)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TeamStat$In_Out$Team1 CONTINUE\0");
				}else if(scorebug.getScorebug_PointBreak().equalsIgnoreCase(KabaddiUtil.AWAY)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TeamStat$In_Out$Team2 CONTINUE\0");
				}
			}else if(scorebug.getScorebug_freetext() != null && !scorebug.getScorebug_freetext().isEmpty()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$FreeText$In_Out CONTINUE\0");
			}
			else if(scorebug.getScorebug_Defender() != null && !scorebug.getScorebug_Defender().isEmpty()) {
				if(scorebug.getScorebug_Defender().equalsIgnoreCase(KabaddiUtil.HOME)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$DefenderStat$In_Out$Team1 CONTINUE\0");
				}else if(scorebug.getScorebug_Defender().equalsIgnoreCase(KabaddiUtil.AWAY)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$DefenderStat$In_Out$Team2 CONTINUE\0");
				}
			}
			scorebug.setScorebug_h2h("");
			scorebug.setScorebug_last_h2h("");
			scorebug.setScorebug_freetext("");
			scorebug.setScorebug_last_freetext("");
			scorebug.setScorebug_PointBreak("");
			scorebug.setScorebug_Defender("");
			scorebug.setScorebug_last_Defender("");
			break;
		}
	}
	public void BaseAndTextColor(PrintWriter print_writer, String whichGraphic, Match match) throws InterruptedException {
		switch (whichGraphic.toUpperCase()) {
		case "IDENT":
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Ident$CenterPart$TeamColour$Team1$img_Base*TEXTURE*IMAGE SET " + base_path +
					match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Ident$CenterPart$TeamColour$Team2$img_Base*TEXTURE*IMAGE SET " + base_path +
					match.getAwayTeam().getTeamBadge() + "\0");

			break;
		case "SCOREBUG":
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Team1$TeamName$img_base*TEXTURE*IMAGE SET " + base_path +
					match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Team2$TeamName$img_base*TEXTURE*IMAGE SET " + base_path +
					match.getAwayTeam().getTeamBadge() + "\0");
			
			//Raider Grp
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$RaiderGrp$Team1$Relection$img_Base*TEXTURE*IMAGE SET " + base_path +
					match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$RaiderGrp$Team2$Relection$img_Base*TEXTURE*IMAGE SET " + base_path +
					match.getAwayTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$RaiderGrp$Team1$Data$img_Text*TEXTURE*IMAGE SET " + text_path +
					match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$RaiderGrp$Team2$Data$img_Text*TEXTURE*IMAGE SET " + text_path +
					match.getAwayTeam().getTeamBadge() + "\0");
			
			//Next Revival
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$NextRevival$Team1$img_Base*TEXTURE*IMAGE SET " + base_path +
					match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$NextRevival$Team2$img_Base*TEXTURE*IMAGE SET " + base_path +
					match.getAwayTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$NextRevival$Team1$Stats$img_Text*TEXTURE*IMAGE SET " + text_path +
					match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$NextRevival$Team2$Stats$img_Text*TEXTURE*IMAGE SET " + text_path +
					match.getAwayTeam().getTeamBadge() + "\0");
			
			//TimeOffCourt
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TimeOffCourt$Team1$img_Base*TEXTURE*IMAGE SET " + base_path +
					match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TimeOffCourt$Team2$img_Base*TEXTURE*IMAGE SET " + base_path +
					match.getAwayTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TimeOffCourt$Team1$Stats$img_Text*TEXTURE*IMAGE SET " + text_path +
					match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TimeOffCourt$Team2$Stats$img_Text*TEXTURE*IMAGE SET " + text_path +
					match.getAwayTeam().getTeamBadge() + "\0");
			
			//DefenderStatGrp
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$DefenderStatGrp$Team1$img_Base*TEXTURE*IMAGE SET " + base_path +
					match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$DefenderStatGrp$Team2$img_Base*TEXTURE*IMAGE SET " + base_path +
					match.getAwayTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$DefenderStatGrp$Team1$Stats$img_Text*TEXTURE*IMAGE SET " + text_path +
					match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$DefenderStatGrp$Team2$Stats$img_Text*TEXTURE*IMAGE SET " + text_path +
					match.getAwayTeam().getTeamBadge() + "\0");
			
			//TeamStatGrp
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TeamStatGrp$Team1$img_Base*TEXTURE*IMAGE SET " + base_path +
					match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TeamStatGrp$Team2$img_Base*TEXTURE*IMAGE SET " + base_path +
					match.getAwayTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TeamStatGrp$Team1$Stats$img_Text*TEXTURE*IMAGE SET " + text_path +
					match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TeamStatGrp$Team2$Stats$img_Text*TEXTURE*IMAGE SET " + text_path +
					match.getAwayTeam().getTeamBadge() + "\0");
			
			//HOME Animations
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Animations$Left$Points$img_Base*TEXTURE*IMAGE SET " + base_path +
					match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Animations$Left$Points$img_Text*TEXTURE*IMAGE SET " + text_path +
					match.getHomeTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Animations$Left$Big_Points$img_Base*TEXTURE*IMAGE SET " + base_path +
					match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Animations$Left$Big_Points$img_Text*TEXTURE*IMAGE SET " + text_path +
					match.getHomeTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Animations$Left$Do_Or_Die$img_Base*TEXTURE*IMAGE SET " + base_path +
					match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Animations$Left$Do_Or_Die$img_Text*TEXTURE*IMAGE SET " + text_path +
					match.getHomeTeam().getTeamBadge() + "\0");
			
			//Away Animations
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Animations$Right$Points$img_Base*TEXTURE*IMAGE SET " + base_path +
					match.getAwayTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Animations$Right$Points$img_Text*TEXTURE*IMAGE SET " + text_path +
					match.getAwayTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Animations$Right$Big_Points$img_Base*TEXTURE*IMAGE SET " + base_path +
					match.getAwayTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Animations$Right$Big_Points$img_Text*TEXTURE*IMAGE SET " + text_path +
					match.getAwayTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Animations$Right$Do_Or_Die$img_Base*TEXTURE*IMAGE SET " + base_path +
					match.getAwayTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Animations$Right$Do_Or_Die$img_Text*TEXTURE*IMAGE SET " + text_path +
					match.getAwayTeam().getTeamBadge() + "\0");
			break;
		}
	}
	
	public void updateScoreAndAnimate(PrintWriter print_writer, int previousScore, int currentScore, String side) {
	    int scoreDifference = currentScore - previousScore;
	    if (scoreDifference > 0) {
	        print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Animations$" + side + "$Points$txt_Points*GEOM*TEXT SET " + 
	                            scoreDifference + " POINT" + KabaddiFunctions.Plural(scoreDifference).toUpperCase() + "\0");
	        print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$" + side + "_Disruptives$Points START\0");
	    }
	}
	public void setPlayerAlpha(PrintWriter print_writer, int noOfPlayersOnCourt, String team) {
	    for (int i = 1; i <= 7; i++) {
	        double alphaValue = (i <= noOfPlayersOnCourt) ? 100.0 : 50.0;
	        print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$" + team + "$TeamName$GameStatus$PlayerIcons$" + i + "*ALPHA*ALPHA SET " + alphaValue + "\0");
	    }
	}
	
	public ScoreBug populateScoreBugIdent(boolean is_this_updating, ScoreBug scorebug, PrintWriter print_writer,int which_side,Match match, 
			String selectedbroadcaster) throws IOException, InterruptedException, SAXException, ParserConfigurationException, FactoryConfigurationError {
		if (match == null) {
			System.out.println("ERROR: ScoreBug -> Match is null");
		} else {
			
			switch(scorebug.getIdent_section()) {
			case "MATCH_VENUE":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Ident$CenterPart$Info$Top$Side" + which_side + "$txt_Info*GEOM*TEXT SET " + 
						match.getMatchIdent().toUpperCase() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Ident$CenterPart$Info$Bottom$Side" + which_side + "$txt_Info*GEOM*TEXT SET " + 
						match.getVenueName() + "\0");
				break;
			case "RESULT":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Ident$CenterPart$Info$Top$Side" + which_side + "$txt_Info*GEOM*TEXT SET " + 
						match.getMatchIdent().toUpperCase() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Ident$CenterPart$Info$Bottom$Side" + which_side + "$txt_Info*GEOM*TEXT SET " + 
						match.getHomeTeamScore() + " - " + match.getAwayTeamScore()  + "\0");
				break;
			}
			
			if(is_this_updating == false) {
				
				BaseAndTextColor(print_writer, "IDENT", match);
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Ident$Team1$TeamName$txt_FirstName*GEOM*TEXT SET " + 
						match.getHomeTeam().getTeamName2() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Ident$Team1$TeamName$txt_LastName*GEOM*TEXT SET " + 
						match.getHomeTeam().getTeamName3() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Ident$Team2$TeamName$txt_FirstName*GEOM*TEXT SET " + 
						match.getAwayTeam().getTeamName2() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Ident$Team2$TeamName$txt_LastName*GEOM*TEXT SET " + 
						match.getAwayTeam().getTeamName3() + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Ident$Team1$LogoGrp$img_Badge*TEXTURE*IMAGE SET " + 
						logo_path + match.getHomeTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Ident$Team2$LogoGrp$img_Badge*TEXTURE*IMAGE SET " + 
						logo_path + match.getAwayTeam().getTeamBadge() + "\0");
			}
		}
		return scorebug;
	}
	public ScoreBug populateScoreBug(boolean is_this_updating, ScoreBug scorebug, PrintWriter print_writer,String viz_sence_path,int which_side,Match match, 
			String selectedbroadcaster) throws IOException, InterruptedException, SAXException, ParserConfigurationException, FactoryConfigurationError {
		if (match == null) {
			System.out.println("ERROR: ScoreBug -> Match is null");
		} else {
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$CenterPart$Info$Bottom$txt_Score1*GEOM*TEXT SET " + 
					match.getHomeTeamScore() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$CenterPart$Info$Bottom$txt_Score2*GEOM*TEXT SET " + 
					match.getAwayTeamScore() + "\0");
			
			scorebug.setHome_previous_score(match.getHomeTeamScore());
			scorebug.setAway_previous_score(match.getAwayTeamScore());
			
			if(match.getApi_Match() != null) {
				setPlayerAlpha(print_writer, match.getApi_Match().getHomeTeamStats().getNo_of_players_on_court(), "Team1");
				setPlayerAlpha(print_writer, match.getApi_Match().getAwayTeamStats().getNo_of_players_on_court(), "Team2");
			}
			if(is_this_updating == false) {

				BaseAndTextColor(print_writer, "SCOREBUG", match);
				
				scorebug.setScorebug_team_status_on_screen(true);
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Team1$TeamName$txt_FirstName*GEOM*TEXT SET " + 
						match.getHomeTeam().getTeamName4() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Team2$TeamName$txt_FirstName*GEOM*TEXT SET " + 
						match.getAwayTeam().getTeamName4() + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Team1$FullName$txt_FirstName*GEOM*TEXT SET " + 
						match.getHomeTeam().getTeamName2() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Team1$FullName$txt_LastName*GEOM*TEXT SET " + 
						match.getHomeTeam().getTeamName3() + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Team2$FullName$txt_FirstName*GEOM*TEXT SET " + 
						match.getAwayTeam().getTeamName2() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Team2$FullName$txt_LastName*GEOM*TEXT SET " + 
						match.getAwayTeam().getTeamName3() + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Team1$LogoGrp$Logo$img_Badge*TEXTURE*IMAGE SET " + 
						logo_path + match.getHomeTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Team2$LogoGrp$Logo$img_Badge*TEXTURE*IMAGE SET " + 
						logo_path + match.getAwayTeam().getTeamBadge() + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$CenterPart$Info$Top$Side2$select_DataType*FUNCTION*Omo*vis_con SET " + "0" + "\0");
				
				switch (match.getClock().getMatchHalves().toUpperCase()) {
				case KabaddiUtil.EXTRA1: case KabaddiUtil.EXTRA2:
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Change_To_FullName SHOW 1.200\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$CenterPart$Info$Top$Side1$select_DataType*FUNCTION*Omo*vis_con SET " + "0" + "\0");
					if(match.getClock().getMatchHalves().equalsIgnoreCase("extra1")) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$CenterPart$Info$Top$Side2$WithoutClock$txt_Half"
								+ "*GEOM*TEXT SET " + "TIE-BREAKER" + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$CenterPart$Info$Top$Side1$WithoutClock$txt_Half"
								+ "*GEOM*TEXT SET " + "TIE BREAKER" + "\0");
					}else if(match.getClock().getMatchHalves().equalsIgnoreCase("extra2")) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$CenterPart$Info$Top$Side2$WithoutClock$txt_Half"
								+ "*GEOM*TEXT SET " + "GOLDEN RAID" + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$CenterPart$Info$Top$Side1$WithoutClock$txt_Half"
								+ "*GEOM*TEXT SET " + "GOLDEN RAID" + "\0");
					}
					break;
				default:
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$CenterPart$Info$Top$Side1$select_DataType*FUNCTION*Omo*vis_con SET " + "1" + "\0");
					if(match.getClock().getMatchHalves().equalsIgnoreCase(KabaddiUtil.FIRST)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$CenterPart$Info$Top$Side2$WithoutClock$txt_Half"
								+ "*GEOM*TEXT SET " + "1st HALF" + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$CenterPart$Info$Top$Side1$WithClock$txt_Half"
								+ "*GEOM*TEXT SET " + "1st HALF" + "\0");
					}else if(match.getClock().getMatchHalves().equalsIgnoreCase(KabaddiUtil.SECOND)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$CenterPart$Info$Top$Side2$WithoutClock$txt_Half"
								+ "*GEOM*TEXT SET " + "2nd HALF" + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$CenterPart$Info$Top$Side1$WithClock$txt_Half"
								+ "*GEOM*TEXT SET " + "2nd HALF" + "\0");
					}else if(match.getClock().getMatchHalves().equalsIgnoreCase("half") || match.getClock().getMatchHalves().equalsIgnoreCase("full")) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$CenterPart$Info$Top$Side2$WithoutClock$txt_Half"
								+ "*GEOM*TEXT SET " + match.getClock().getMatchHalves().toUpperCase() + " TIME" + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$CenterPart$Info$Top$Side1$WithClock$txt_Half"
								+ "*GEOM*TEXT SET " + match.getClock().getMatchHalves().toUpperCase() + " TIME" + "\0");
					}
					break;
				}
			}
		}
		return scorebug;
	}
	public ScoreBug populateRaider(ScoreBug scorebug, PrintWriter print_writer,String player_id,Match match, KabaddiService kabaddiservice, String selectedbroadcaster) throws IOException, InterruptedException {
		if (match == null) {
			System.out.println("ERROR: ScoreBug -> Match is null");
		} else {
			
			Player player = kabaddiservice.getAllPlayer().stream().filter(plyrs -> plyrs.getPlayerId() == Integer.valueOf(player_id.split(",")[0])).findAny().orElse(null);
			
			if(scorebug.getScorebug_which_team_raid().equalsIgnoreCase(KabaddiUtil.HOME)) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$RaiderGrp$Team1$txt_Number*GEOM*TEXT SET " + player.getJersey_number() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$RaiderGrp$Team1$txt_Name*GEOM*TEXT SET " + player.getFull_name().toUpperCase() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$RaiderGrp$Team1$txt_Role*GEOM*TEXT SET " + "RAIDER" + "\0");
				
				//STATS
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$PlayerStatGrp$Team1$Stats$Side1$txt_Title1*GEOM*TEXT SET " + 
						"RAIDS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$PlayerStatGrp$Team1$Stats$Side1$txt_Title2*GEOM*TEXT SET " + 
						"RAID POINTS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$PlayerStatGrp$Team1$Stats$Side1$txt_Title3*GEOM*TEXT SET " + 
						"RAID SR" + "\0");
				
				for(PlayerStats plyrStat : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
					if(plyrStat.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$PlayerStatGrp$Team1$Stats$Side1$txt_Figure1*GEOM*TEXT SET " + 
								plyrStat.getRaids().get(0).getTotalRaids() + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$PlayerStatGrp$Team1$Stats$Side1$txt_Figure2*GEOM*TEXT SET " + 
								plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
						
						if(plyrStat.getRaids().get(0).getTotalRaids() > 0) {
							double sr_val = (((double)plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() / 
									(double)plyrStat.getRaids().get(0).getTotalRaids()) * 100);
							
							if(sr_val > 0) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$PlayerStatGrp$Team1$Stats$Side1$txt_Figure3*GEOM*TEXT SET " + 
										(int)sr_val + "\0");
							}else {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$PlayerStatGrp$Team1$Stats$Side1$txt_Figure3*GEOM*TEXT SET " + 
										"-" + "\0");
							}
						}else {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$PlayerStatGrp$Team1$Stats$Side1$txt_Figure3*GEOM*TEXT SET " + 
									"-" + "\0");
						}
					}
				}
				
			}else if(scorebug.getScorebug_which_team_raid().equalsIgnoreCase(KabaddiUtil.AWAY)) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$RaiderGrp$Team2$txt_Number*GEOM*TEXT SET " + player.getJersey_number() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$RaiderGrp$Team2$txt_Name*GEOM*TEXT SET " + player.getFull_name().toUpperCase() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$RaiderGrp$Team2$txt_Role*GEOM*TEXT SET " + "RAIDER" + "\0");
				
				//STATS
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$PlayerStatGrp$Team2$Stats$Side1$txt_Title1*GEOM*TEXT SET " + 
						"RAIDS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$PlayerStatGrp$Team2$Stats$Side1$txt_Title2*GEOM*TEXT SET " + 
						"RAID POINTS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$PlayerStatGrp$Team2$Stats$Side1$txt_Title3*GEOM*TEXT SET " + 
						"RAID SR" + "\0");
				
				for(PlayerStats plyrStat : match.getApi_Match().getAwayTeamStats().getPlayerStats()) {
					if(plyrStat.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$PlayerStatGrp$Team2$Stats$Side1$txt_Figure1*GEOM*TEXT SET " + 
								plyrStat.getRaids().get(0).getTotalRaids() + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$PlayerStatGrp$Team2$Stats$Side1$txt_Figure2*GEOM*TEXT SET " + 
								plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
						
						if(plyrStat.getRaids().get(0).getTotalRaids() > 0) {
							double sr_val = (((double)plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() / 
									(double)plyrStat.getRaids().get(0).getTotalRaids()) * 100);
							
							if(sr_val > 0) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$PlayerStatGrp$Team2$Stats$Side1$txt_Figure3*GEOM*TEXT SET " + 
										(int)sr_val + "\0");
							}else {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$PlayerStatGrp$Team2$Stats$Side1$txt_Figure3*GEOM*TEXT SET " + 
										"-" + "\0");
							}
						}else {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$PlayerStatGrp$Team2$Stats$Side1$txt_Figure3*GEOM*TEXT SET " + 
									"-" + "\0");
						}
					}
				}
			}
		}
		return scorebug;
	}
	
	public ScoreBug populateScoreBugH2H(boolean is_this_updating, ScoreBug scorebug, PrintWriter print_writer,int which_side, Match match, 
			String selectedbroadcaster) throws IOException, InterruptedException, SAXException, ParserConfigurationException, FactoryConfigurationError {
		if (match == null) {
			System.out.println("ERROR: ScoreBug -> Match is null");
		} else {
			
			switch(scorebug.getScorebug_h2h()) {
			case "FIVE":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure1*GEOM*TEXT SET " + 
						match.getApi_Match().getHomeTeamStats().getPointsNminutes().getFive() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Title*GEOM*TEXT SET " + 
						"LAST 5 MINS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure2*GEOM*TEXT SET " + 
						match.getApi_Match().getAwayTeamStats().getPointsNminutes().getFive() + "\0");
				break;
			case "TEN":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure1*GEOM*TEXT SET " + 
						match.getApi_Match().getHomeTeamStats().getPointsNminutes().getTen() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Title*GEOM*TEXT SET " + 
						"LAST 10 MINS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure2*GEOM*TEXT SET " + 
						match.getApi_Match().getAwayTeamStats().getPointsNminutes().getTen() + "\0");
				break;
			case "ALL_OUT":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure1*GEOM*TEXT SET " + 
						match.getApi_Match().getHomeTeamStats().getPoints().get(0).getAll_out_points() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Title*GEOM*TEXT SET " + 
						"ALL OUT POINTS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure2*GEOM*TEXT SET " + 
						match.getApi_Match().getAwayTeamStats().getPoints().get(0).getAll_out_points() + "\0");
				break;
			case "BOUNS_POINTS":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure1*GEOM*TEXT SET " + 
						match.getApi_Match().getHomeTeamStats().getPoints().get(0).getRaid_points().get(0).getRaidBounsPoints() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Title*GEOM*TEXT SET " + 
						"BOUNS POINTS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure2*GEOM*TEXT SET " + 
						match.getApi_Match().getAwayTeamStats().getPoints().get(0).getRaid_points().get(0).getRaidBounsPoints() + "\0");
				break;
			case "RAID_POINTS":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure1*GEOM*TEXT SET " + 
						match.getApi_Match().getHomeTeamStats().getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Title*GEOM*TEXT SET " + 
						"RAID POINTS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure2*GEOM*TEXT SET " + 
						match.getApi_Match().getAwayTeamStats().getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
				break;
			case "UNSUCCESSFUL_RAIDS":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure1*GEOM*TEXT SET " + 
						match.getApi_Match().getHomeTeamStats().getRaids().get(0).getUnsuccessfulRaids() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Title*GEOM*TEXT SET " + 
						"UNSUCCESSFUL RAIDS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure2*GEOM*TEXT SET " + 
						match.getApi_Match().getAwayTeamStats().getRaids().get(0).getUnsuccessfulRaids() + "\0");
				break;
			case "SUCCESSFUL_RAIDS":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure1*GEOM*TEXT SET " + 
						match.getApi_Match().getHomeTeamStats().getRaids().get(0).getSuccessfulRaids() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Title*GEOM*TEXT SET " + 
						"SUCCESSFUL RAIDS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure2*GEOM*TEXT SET " + 
						match.getApi_Match().getAwayTeamStats().getRaids().get(0).getSuccessfulRaids() + "\0");
				break;
			case "SUPER_RAIDS":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure1*GEOM*TEXT SET " + 
						match.getApi_Match().getHomeTeamStats().getRaids().get(0).getSuperRaids() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Title*GEOM*TEXT SET " + 
						"SUPER RAIDS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure2*GEOM*TEXT SET " + 
						match.getApi_Match().getAwayTeamStats().getRaids().get(0).getSuperRaids() + "\0");
				break;
			case "TACKLE_POINTS":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure1*GEOM*TEXT SET " + 
						match.getApi_Match().getHomeTeamStats().getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Title*GEOM*TEXT SET " + 
						"TACKLE POINTS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure2*GEOM*TEXT SET " + 
						match.getApi_Match().getAwayTeamStats().getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
				break;
			case "UNSUCCESSFUL_TACKLES":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure1*GEOM*TEXT SET " + 
						match.getApi_Match().getHomeTeamStats().getTackles().get(0).getUnsuccessfulTackles() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Title*GEOM*TEXT SET " + 
						"UNSUCCESSFUL TACKLES" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure2*GEOM*TEXT SET " + 
						match.getApi_Match().getAwayTeamStats().getTackles().get(0).getUnsuccessfulTackles() + "\0");
				break;
			case "SUCCESSFUL_TACKLES":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure1*GEOM*TEXT SET " + 
						match.getApi_Match().getHomeTeamStats().getTackles().get(0).getSuccessfulTackles() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Title*GEOM*TEXT SET " + 
						"SUCCESSFUL TACKLES" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure2*GEOM*TEXT SET " + 
						match.getApi_Match().getAwayTeamStats().getTackles().get(0).getSuccessfulTackles() + "\0");
				break;
			case "SUPER_TACKLE":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure1*GEOM*TEXT SET " + 
						match.getApi_Match().getHomeTeamStats().getTackles().get(0).getSuperTackles() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Title*GEOM*TEXT SET " + 
						"SUPER TACKLES" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure2*GEOM*TEXT SET " + 
						match.getApi_Match().getAwayTeamStats().getTackles().get(0).getSuperTackles() + "\0");
				break;
			}
			scorebug.setScorebug_last_h2h(scorebug.getScorebug_h2h());
		}
		return scorebug;
	}
	
	public ScoreBug populateScoreBugPointBreak(boolean is_this_updating, ScoreBug scorebug, PrintWriter print_writer,int which_side,Match match, 
			String selectedbroadcaster) throws IOException, InterruptedException, SAXException, ParserConfigurationException, FactoryConfigurationError {
		if (match == null) {
			System.out.println("ERROR: ScoreBug -> Match is null");
		} else {
			
			switch(scorebug.getScorebug_PointBreak()) {
			case KabaddiUtil.HOME:
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TeamStatGrp$Team1$Stats$Side1$txt_Title*GEOM*TEXT SET " + 
						"POINTS BREAK-UP" + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TeamStatGrp$Team1$Stats$Side1$txt_Title1*GEOM*TEXT SET " + 
						"RAIDS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TeamStatGrp$Team1$Stats$Side1$txt_Title2*GEOM*TEXT SET " + 
						"TACKLES" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TeamStatGrp$Team1$Stats$Side1$txt_Title3*GEOM*TEXT SET " + 
						"OTHER" + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TeamStatGrp$Team1$Stats$Side1$txt_Figure1*GEOM*TEXT SET " + 
						match.getApi_Match().getHomeTeamStats().getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TeamStatGrp$Team1$Stats$Side1$txt_Figure2*GEOM*TEXT SET " + 
						match.getApi_Match().getHomeTeamStats().getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TeamStatGrp$Team1$Stats$Side1$txt_Figure3*GEOM*TEXT SET " + 
						(match.getApi_Match().getHomeTeamStats().getPoints().get(0).getExtra_points() + 
								match.getApi_Match().getHomeTeamStats().getPoints().get(0).getAll_out_points()) + "\0");
				break;
			case KabaddiUtil.AWAY:
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TeamStatGrp$Team2$Stats$Side1$txt_Title*GEOM*TEXT SET " + 
						"POINTS BREAK-UP" + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TeamStatGrp$Team2$Stats$Side1$txt_Title1*GEOM*TEXT SET " + 
						"RAIDS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TeamStatGrp$Team2$Stats$Side1$txt_Title2*GEOM*TEXT SET " + 
						"TACKLES" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TeamStatGrp$Team2$Stats$Side1$txt_Title3*GEOM*TEXT SET " + 
						"OTHER" + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TeamStatGrp$Team2$Stats$Side1$txt_Figure1*GEOM*TEXT SET " + 
						match.getApi_Match().getAwayTeamStats().getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TeamStatGrp$Team2$Stats$Side1$txt_Figure2*GEOM*TEXT SET " + 
						match.getApi_Match().getAwayTeamStats().getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TeamStatGrp$Team2$Stats$Side1$txt_Figure3*GEOM*TEXT SET " + 
						(match.getApi_Match().getAwayTeamStats().getPoints().get(0).getExtra_points() + 
								match.getApi_Match().getAwayTeamStats().getPoints().get(0).getAll_out_points()) + "\0");
				break;
			}
			scorebug.setScorebug_last_PointBreak(scorebug.getScorebug_PointBreak());
		}
		return scorebug;
	}
	public ScoreBug populateScoreBugDefender(boolean is_this_updating, ScoreBug scorebug, PrintWriter print_writer, int ApiPlayerId, int which_side,Match match, 
			KabaddiService kabaddiservice, String selectedbroadcaster) throws IOException, InterruptedException, SAXException, ParserConfigurationException, FactoryConfigurationError {
		if (match == null) {
			System.out.println("ERROR: ScoreBug -> Match is null");
		} else {
			
			Player player = kabaddiservice.getAllPlayer().stream().filter(plyrs -> Integer.valueOf(plyrs.getPlayerAPIId()) == ApiPlayerId).findAny().orElse(null);
			
			switch(scorebug.getScorebug_Defender()) {
			case KabaddiUtil.HOME:
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$DefenderStatGrp$Team1$Stats$Side" + which_side + "$PlayerName$txt_Number"
						+ "*GEOM*TEXT SET " + player.getJersey_number() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$DefenderStatGrp$Team1$Stats$Side" + which_side + "$PlayerName$txt_FirstName"
						+ "*GEOM*TEXT SET " + player.getFirstname() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$DefenderStatGrp$Team1$Stats$Side" + which_side + "$PlayerName$txt_Lastname"
						+ "*GEOM*TEXT SET " + (player.getSurname() != null ? player.getSurname() : "") + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$DefenderStatGrp$Team1$Stats$Side" + which_side + "$txt_Title1*GEOM*TEXT SET " + 
						"TACKLES" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$DefenderStatGrp$Team1$Stats$Side" + which_side + "$txt_Title2*GEOM*TEXT SET " + 
						"TACKLE PTS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$DefenderStatGrp$Team1$Stats$Side" + which_side + "$txt_Title3*GEOM*TEXT SET " + 
						"TACKLE SR" + "\0");
				
				for(PlayerStats plyrStat : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
					if(plyrStat.getPlayerId() == ApiPlayerId) {
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$DefenderStatGrp$Team1$Stats$Side" + which_side + "$txt_Figure1*GEOM*TEXT SET " + 
								plyrStat.getTackles().get(0).getTotalTackles() + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$DefenderStatGrp$Team1$Stats$Side" + which_side + "$txt_Figure2*GEOM*TEXT SET " + 
								plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
						
						if(plyrStat.getTackles().get(0).getTotalTackles() > 0) {
							double sr_val = (((double)plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() / 
									(double)plyrStat.getTackles().get(0).getTotalTackles()) * 100);
							
							if(sr_val > 0) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$DefenderStatGrp$Team1$Stats$Side" + which_side + 
										"$txt_Figure3*GEOM*TEXT SET " + (int)sr_val + "\0");
							}else {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$DefenderStatGrp$Team1$Stats$Side" + which_side + 
										"$txt_Figure3*GEOM*TEXT SET " + "-" + "\0");
							}
						}else {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$DefenderStatGrp$Team1$Stats$Side" + which_side + 
									"$txt_Figure3*GEOM*TEXT SET " + "-" + "\0");
						}
					}
				}
				
				break;
			case KabaddiUtil.AWAY:
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$DefenderStatGrp$Team2$Stats$Side" + which_side + "$PlayerName$txt_Number"
						+ "*GEOM*TEXT SET " + player.getJersey_number() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$DefenderStatGrp$Team2$Stats$Side" + which_side + "$PlayerName$txt_FirstName"
						+ "*GEOM*TEXT SET " + player.getFirstname() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$DefenderStatGrp$Team2$Stats$Side" + which_side + "$PlayerName$txt_Lastname"
						+ "*GEOM*TEXT SET " + (player.getSurname() != null ? player.getSurname() : "") + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$DefenderStatGrp$Team2$Stats$Side" + which_side + "$txt_Title1*GEOM*TEXT SET " + 
						"TACKLES" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$DefenderStatGrp$Team2$Stats$Side" + which_side + "$txt_Title2*GEOM*TEXT SET " + 
						"TACKLE PTS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$DefenderStatGrp$Team2$Stats$Side" + which_side + "$txt_Title3*GEOM*TEXT SET " + 
						"TACKLE SR" + "\0");
				
				for(PlayerStats plyrStat : match.getApi_Match().getAwayTeamStats().getPlayerStats()) {
					if(plyrStat.getPlayerId() == ApiPlayerId) {
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$DefenderStatGrp$Team2$Stats$Side" + which_side + "$txt_Figure1*GEOM*TEXT SET " + 
								plyrStat.getTackles().get(0).getTotalTackles() + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$DefenderStatGrp$Team2$Stats$Side" + which_side + "$txt_Figure2*GEOM*TEXT SET " + 
								plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
						
						if(plyrStat.getTackles().get(0).getTotalTackles() > 0) {
							double sr_val = (((double)plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() / 
									(double)plyrStat.getTackles().get(0).getTotalTackles()) * 100);
							
							if(sr_val > 0) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$DefenderStatGrp$Team2$Stats$Side" + which_side + 
										"$txt_Figure3*GEOM*TEXT SET " + (int)sr_val + "\0");
							}else {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$DefenderStatGrp$Team2$Stats$Side" + which_side + 
										"$txt_Figure3*GEOM*TEXT SET " + "-" + "\0");
							}
						}else {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$DefenderStatGrp$Team2$Stats$Side" + which_side + 
									"$txt_Figure3*GEOM*TEXT SET " + "-" + "\0");
						}
					}
				}
				break;
			}
			scorebug.setScorebug_last_Defender(scorebug.getScorebug_Defender());
		}
		return scorebug;
	}
	public ScoreBug populateScoreBugFreeText(boolean is_this_updating, ScoreBug scorebug, PrintWriter print_writer, int which_side, List<InfobarStats> freeTexts, 
			String selectedbroadcaster) throws IOException, InterruptedException, SAXException, ParserConfigurationException, FactoryConfigurationError {
		
		for(InfobarStats freetext : freeTexts) {
			if(freetext.getOrder() == Integer.valueOf(scorebug.getScorebug_freetext())) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$FreeTextGrp$Side" + which_side + "$txt_Title*GEOM*TEXT SET " + 
						freetext.getText1() + "\0");
			}
		}
		
		scorebug.setScorebug_last_freetext(scorebug.getScorebug_freetext());
		
		return scorebug;
	}
	public ScoreBug populateScoreBugNextRevival(boolean is_this_updating, ScoreBug scorebug, PrintWriter print_writer, String which_team, Match match,
			List<Player> players, String selectedbroadcaster) throws IOException, InterruptedException, SAXException, ParserConfigurationException, FactoryConfigurationError {
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$NextRevival$Team1$Stats$Side1$txt_Title*GEOM*TEXT SET " + "NEXT REVIVAL" + "\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$NextRevival$Team2$Stats$Side1$txt_Title*GEOM*TEXT SET " + "NEXT REVIVAL" + "\0");
		
		switch(which_team) {
		case KabaddiUtil.HOME:
			for(PlayerStats playr : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
				if(playr.getPlayer_revival_order() != null && Integer.valueOf(playr.getPlayer_revival_order()) == 1) {
					
					Player player = players.stream().filter(plyrs -> Integer.valueOf(plyrs.getPlayerAPIId()) == playr.getPlayerId()).findAny().orElse(null);
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$NextRevival$Team1$Stats$Side1$Name$txt_Number*GEOM*TEXT SET " + 
							player.getJersey_number() + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$NextRevival$Team1$Stats$Side1$Name$txt_FirstName*GEOM*TEXT SET " + 
							player.getFirstname() + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$NextRevival$Team1$Stats$Side1$Name$txt_LastName*GEOM*TEXT SET " + 
							(player.getSurname() != null ? player.getSurname() : "")  + "\0");
					break;
				}
			}
			break;
		case KabaddiUtil.AWAY:
			for(PlayerStats playr : match.getApi_Match().getAwayTeamStats().getPlayerStats()) {
				if(playr.getPlayer_revival_order() != null && Integer.valueOf(playr.getPlayer_revival_order()) == 1) {
					
					Player player = players.stream().filter(plyrs -> Integer.valueOf(plyrs.getPlayerAPIId()) == playr.getPlayerId()).findAny().orElse(null);
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$NextRevival$Team2$Stats$Side1$Name$txt_Number*GEOM*TEXT SET " + 
							player.getJersey_number() + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$NextRevival$Team2$Stats$Side1$Name$txt_FirstName*GEOM*TEXT SET " + 
							player.getFirstname() + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$NextRevival$Team2$Stats$Side1$Name$txt_LastName*GEOM*TEXT SET " + 
							(player.getSurname() != null ? player.getSurname() : "") + "\0");
					break;
				}
			}
			break;
		}
		return scorebug;
	}
	public ScoreBug populateScoreBugHomeTimeOut(boolean is_this_updating, ScoreBug scorebug, PrintWriter print_writer, Match match, KabaddiService kabaddiservice, 
			String selectedbroadcaster) throws IOException, InterruptedException, SAXException, ParserConfigurationException, FactoryConfigurationError {
		if(is_this_updating == false) {
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TimeOffCourt$Team1$Stats$Side1$Name$txt_Title*GEOM*TEXT SET " + 
					"TIME OFF COURT" + "\0");
			print_writer.println("-1 CLOCK3 STOP\0");
			
			for(PlayerStats playr : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
				if(Integer.valueOf(playr.getPlayerId()) == scorebug.getTime_out_player()) {
					print_writer.println("-1 CLOCK3*TIME SET " + playr.getTime_off_court() + "\0");
					if(match.getClock().getMatchTimeStatus().equalsIgnoreCase(KabaddiUtil.START)) {
						print_writer.println("-1 CLOCK3 CONT\0");
					}
					break;
				}
			}
			
			Player player = kabaddiservice.getAllPlayer().stream().filter(plyrs -> Integer.valueOf(plyrs.getPlayerAPIId()) == 
					scorebug.getTime_out_player()).findAny().orElse(null);
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TimeOffCourt$Team1$Stats$Side1$Name$txt_Number*GEOM*TEXT SET " + 
					player.getJersey_number() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TimeOffCourt$Team1$Stats$Side1$Name$txt_FirstName*GEOM*TEXT SET " + 
					player.getFirstname() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TimeOffCourt$Team1$Stats$Side1$Name$txt_LastName*GEOM*TEXT SET " + 
					(player.getSurname() != null ? player.getSurname() : "") + "\0");
		}
		return scorebug;
	}
	public ScoreBug populateScoreBugAwayTimeOut(boolean is_this_updating, ScoreBug scorebug, PrintWriter print_writer, Match match, 
		KabaddiService kabaddiservice,String selectedbroadcaster) throws 
		IOException, InterruptedException, SAXException, ParserConfigurationException, FactoryConfigurationError {
		
		if(is_this_updating == false) {
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TimeOffCourt$Team2$Stats$Side1$Name$txt_Title*GEOM*TEXT SET " + 
					"TIME OFF COURT" + "\0");
			
			print_writer.println("-1 CLOCK4 STOP\0");
			
			for(PlayerStats playr : match.getApi_Match().getAwayTeamStats().getPlayerStats()) {
				if(Integer.valueOf(playr.getPlayerId()) == scorebug.getTime_out_player()) {
					print_writer.println("-1 CLOCK4*TIME SET " + playr.getTime_off_court() + "\0");
					if(match.getClock().getMatchTimeStatus().equalsIgnoreCase(KabaddiUtil.START)) {
						print_writer.println("-1 CLOCK4 CONT\0");
					}
					break;
				}
			}
			
			Player player = kabaddiservice.getAllPlayer().stream().filter(plyrs -> Integer.valueOf(plyrs.getPlayerAPIId()) == 
					scorebug.getTime_out_player()).findAny().orElse(null);
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TimeOffCourt$Team2$Stats$Side1$Name$txt_Number*GEOM*TEXT SET " + 
					player.getJersey_number() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TimeOffCourt$Team2$Stats$Side1$Name$txt_FirstName*GEOM*TEXT SET " + 
					player.getFirstname() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TimeOffCourt$Team2$Stats$Side1$Name$txt_LastName*GEOM*TEXT SET " + 
					(player.getSurname() != null ? player.getSurname() : "")  + "\0");
		}
		return scorebug;
	}
	
	public void populateBugsDb(PrintWriter print_writer, String viz_scene, Bugs bug, String selectedbroadcaster) {
		
		for (int i = 1; i <= 2; i++) {
		    print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Bugs$Select_BugStyle$2$txt_Stat"+i+"*ACTIVE SET 0\0");
		    print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Bugs$Select_BugStyle$2$txt_Value"+i+"*ACTIVE SET 0\0");
		}

		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Bugs$Select_BugStyle$1$txt_Info*GEOM*TEXT SET " + 
				(bug.getText1() != null && !bug.getText1().isEmpty() ? bug.getText1() : "") + "\0");

		String[] txt = {bug.getText2(), bug.getText3(),bug.getText4(), bug.getText5()};
		int count = 0;
		for (String t : txt) if (t != null) count++;

		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Bugs$Select_BugStyle*FUNCTION*Omo*vis_con SET " + (count > 0 ? "1" : "0") + "\0");

		if (count > 0) {
		    if (bug.getText2() != null) {
		        print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Bugs$Select_BugStyle$2$txt_Stat1*ACTIVE SET 1\0");
		        print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Bugs$Select_BugStyle$2$txt_Stat1*GEOM*TEXT SET " + bug.getText2() + "\0");
		    }
		    if (bug.getText3() != null) {
		        print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Bugs$Select_BugStyle$2$txt_Value1*ACTIVE SET 1\0");
		        print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Bugs$Select_BugStyle$2$txt_Value1*GEOM*TEXT SET " + bug.getText3() + "\0");
		    }
		    if (bug.getText4() != null) {
		        print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Bugs$Select_BugStyle$2$txt_Stat2*ACTIVE SET 1\0");
		        print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Bugs$Select_BugStyle$2$txt_Stat2*GEOM*TEXT SET " + bug.getText4() + "\0");
		    }
		    if (bug.getText5() != null) {
		        print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Bugs$Select_BugStyle$2$txt_Value2*ACTIVE SET 1\0");
		        print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Bugs$Select_BugStyle$2$txt_Value2*GEOM*TEXT SET " + bug.getText5() + "\0");
		    }
		}
		
	}
	public void populatePointsTableMini(PrintWriter print_writer,String viz_scene,int startValue,List<LeagueTeam> points_table,Match match,
			String selectedbroadcaster, KabaddiService kabaddiService, int whichSide) throws InterruptedException, IOException
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		} else {
			
			String cout ="";
			int row_id=0; 
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$TopLine$Header$txt_Header*GEOM*TEXT SET STANDINGS - UPKL SEASON 2\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Title$PointData$txt_Played*GEOM*TEXT SET " + "" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Title$PointData$txt_Won*GEOM*TEXT SET " + "P" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Title$PointData$txt_SD*GEOM*TEXT SET " + "SD" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Title$PointData$txt_Points*GEOM*TEXT SET " + "POINTS" + "\0");
			
			for(int i=(startValue-1);i<=points_table.size()-1;i++) {
				row_id = row_id + 1;
				if(row_id <=6) {
					if(points_table.get(i).getTeamName().equalsIgnoreCase(match.getHomeTeam().getTeamBadge()) || 
							points_table.get(i).getTeamName().equalsIgnoreCase(match.getAwayTeam().getTeamBadge())) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Side" + whichSide + "$Rows$" + row_id + "$StandingData$"
								+ "Select_Highlight*FUNCTION*Omo*vis_con SET " + "1" +"\0");
						cout = "Highlight";
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Side" + whichSide + "$Rows$" + row_id + "$StandingData$"
								+ "Select_Highlight*FUNCTION*Omo*vis_con SET " + "0" +"\0");
						cout = "Dehighlight";
					}
					
					if(points_table.get(i).getQualifiedStatus().trim().equalsIgnoreCase("Q")) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Side" + whichSide + "$Rows$" + row_id + "$Select_Highlight$" 
								+ cout + "$PointDataAll$txt_Position*GEOM*TEXT SET " + "Q" + "\0");
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Side" + whichSide + "$Rows$" + row_id + "$Select_Highlight$" 
								+ cout + "$PointDataAll$txt_Position*GEOM*TEXT SET " + (i+1) + "\0");
					}
					
					for(Team tm : kabaddiService.getTeams()) {
						if(tm.getTeamBadge().equalsIgnoreCase(points_table.get(i).getTeamName())) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Side" + whichSide + "$Rows$" + row_id + "$Select_Highlight$" 
									+ cout + "$Name$txt_Name*GEOM*TEXT SET " + tm.getTeamName4() + "\0");
						}
					}
					
//					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Side" + whichSide + "$Rows$" + row_id + "$Select_Highlight$" 
//							+ cout + "$PointDataAll$PointData$txt_Played*GEOM*TEXT SET " + points_table.get(i).getPlayed() + "\0");
//					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Side" + whichSide + "$Rows$" + row_id + "$Select_Highlight$" 
//							+ cout + "$PointDataAll$PointData$txt_Won*GEOM*TEXT SET " + points_table.get(i).getWon() + "\0");
//					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Side" + whichSide + "$Rows$" + row_id + "$Select_Highlight$" 
//							+ cout + "$PointDataAll$PointData$txt_Points*GEOM*TEXT SET " + points_table.get(i).getGD() + "\0");
//					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Side" + whichSide + "$Rows$" + row_id + "$Select_Highlight$" 
//							+ cout + "$PointDataAll$PointData$txt_NRR*GEOM*TEXT SET " + points_table.get(i).getPoints() + "\0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Side" + whichSide + "$Rows$" + row_id + "$Select_Highlight$" 
							+ cout + "$PointDataAll$PointData$txt_Played*GEOM*TEXT SET " + "" + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Side" + whichSide + "$Rows$" + row_id + "$Select_Highlight$" 
							+ cout + "$PointDataAll$PointData$txt_Won*GEOM*TEXT SET " + points_table.get(i).getPlayed() + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Side" + whichSide + "$Rows$" + row_id + "$Select_Highlight$" 
							+ cout + "$PointDataAll$PointData$txt_Points*GEOM*TEXT SET " + points_table.get(i).getGD() + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Side" + whichSide + "$Rows$" + row_id + "$Select_Highlight$" 
							+ cout + "$PointDataAll$PointData$txt_NRR*GEOM*TEXT SET " + points_table.get(i).getPoints() + "\0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Side" + whichSide + "$Rows$" + row_id + "$Select_Highlight$" 
							+ cout + "$Select_Status*FUNCTION*Omo*vis_con SET " + "0" +"\0");
				}else {
					break;
				}
			}
		}
	}
	public void populatePointsTableStanding(PrintWriter print_writer,String viz_scene,List<LeagueTeam> points_table,List<LeagueTeam> new_points_table,Match match,
			String selectedbroadcaster, KabaddiService kabaddiService, int startValue, int whichSide) throws InterruptedException, IOException
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		} else {
			
			String cout ="";
			int row_id=0;
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$TopLine$Header$txt_Header*GEOM*TEXT SET " + "AS IT STANDS - UPKL SEASON 2" + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Title$PointData$txt_Played*GEOM*TEXT SET " + "" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Title$PointData$txt_Won*GEOM*TEXT SET " + "P" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Title$PointData$txt_SD*GEOM*TEXT SET " + "SD" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Title$PointData$txt_Points*GEOM*TEXT SET " + "POINTS" + "\0");
			
			for(int i=(startValue-1);i<=new_points_table.size()-1;i++) {
				row_id = row_id + 1;
				if(row_id <=6) {
					for(int j=0;j<=points_table.size()-1;j++) {
						//System.out.println("NEW : " + new_points_table.get(j).getTeamName() +  " - " + j);
						if(points_table.get(j).getTeamName().equalsIgnoreCase(new_points_table.get(i).getTeamName())) {
							if(i>j) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Side" + whichSide + "$Rows$" + row_id + "$Select_Highlight"
										+ "$Highlight$Select_Status*FUNCTION*Omo*vis_con SET " + "3" +"\0");
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Side" + whichSide + "$Rows$" + row_id + "$Select_Highlight"
										+ "$Dehighlight$Select_Status*FUNCTION*Omo*vis_con SET " + "3" +"\0");
							}else if(i<j) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Side" + whichSide + "$Rows$" + row_id + "$Select_Highlight"
										+ "$Highlight$Select_Status*FUNCTION*Omo*vis_con SET " + "2" +"\0");
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Side" + whichSide + "$Rows$" + row_id + "$Select_Highlight"
										+ "$Dehighlight$Select_Status*FUNCTION*Omo*vis_con SET " + "2" +"\0");
							}else if(i==j) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Side" + whichSide + "$Rows$" + row_id + "$Select_Highlight"
										+ "$Highlight$Select_Status*FUNCTION*Omo*vis_con SET " + "1" +"\0");
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Side" + whichSide + "$Rows$" + row_id + "$Select_Highlight"
										+ "$Dehighlight$Select_Status*FUNCTION*Omo*vis_con SET " + "1" +"\0");
							}
						}
					}
					
					
					if(new_points_table.get(i).getTeamName().equalsIgnoreCase(match.getHomeTeam().getTeamBadge()) || 
							new_points_table.get(i).getTeamName().equalsIgnoreCase(match.getAwayTeam().getTeamBadge())) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Side" + whichSide + "$Rows$" + row_id + "$StandingData$"
								+ "Select_Highlight*FUNCTION*Omo*vis_con SET " + "1" +"\0");
						cout = "Highlight";
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Side" + whichSide + "$Rows$" + row_id + "$StandingData$"
								+ "Select_Highlight*FUNCTION*Omo*vis_con SET " + "0" +"\0");
						cout = "Dehighlight";
					}
					
					if(new_points_table.get(i).getQualifiedStatus().trim().equalsIgnoreCase("Q")) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Side" + whichSide + "$Rows$" + row_id + "$Select_Highlight$" 
								+ cout + "$PointDataAll$txt_Position*GEOM*TEXT SET " + "Q" + "\0");
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Side" + whichSide + "$Rows$" + row_id + "$Select_Highlight$" 
								+ cout + "$PointDataAll$txt_Position*GEOM*TEXT SET " + (i+1) + "\0");
					}
					
					for(Team tm : kabaddiService.getTeams()) {
						if(tm.getTeamBadge().equalsIgnoreCase(new_points_table.get(i).getTeamName())) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Side" + whichSide + "$Rows$" + row_id + "$Select_Highlight$" 
									+ cout + "$Name$txt_Name*GEOM*TEXT SET " + tm.getTeamName4() + "\0");
						}
					}
					
//					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Side" + whichSide + "$Rows$" + row_id + "$Select_Highlight$" 
//							+ cout + "$PointDataAll$PointData$txt_Played*GEOM*TEXT SET " + new_points_table.get(i).getPlayed() + "\0");
//					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Side" + whichSide + "$Rows$" + row_id + "$Select_Highlight$" 
//							+ cout + "$PointDataAll$PointData$txt_Won*GEOM*TEXT SET " + new_points_table.get(i).getWon() + "\0");
//					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Side" + whichSide + "$Rows$" + row_id + "$Select_Highlight$" 
//							+ cout + "$PointDataAll$PointData$txt_Points*GEOM*TEXT SET " + new_points_table.get(i).getGD() + "\0");
//					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Side" + whichSide + "$Rows$" + row_id + "$Select_Highlight$" 
//							+ cout + "$PointDataAll$PointData$txt_NRR*GEOM*TEXT SET " + new_points_table.get(i).getPoints() + "\0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Side" + whichSide + "$Rows$" + row_id + "$Select_Highlight$" 
							+ cout + "$PointDataAll$PointData$txt_Played*GEOM*TEXT SET " + "" + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Side" + whichSide + "$Rows$" + row_id + "$Select_Highlight$" 
							+ cout + "$PointDataAll$PointData$txt_Won*GEOM*TEXT SET " + new_points_table.get(i).getPlayed() + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Side" + whichSide + "$Rows$" + row_id + "$Select_Highlight$" 
							+ cout + "$PointDataAll$PointData$txt_Points*GEOM*TEXT SET " + new_points_table.get(i).getGD() + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$SubLine$Side" + whichSide + "$Rows$" + row_id + "$Select_Highlight$" 
							+ cout + "$PointDataAll$PointData$txt_NRR*GEOM*TEXT SET " + new_points_table.get(i).getPoints() + "\0");
				}else {
					break;
				}
			}
		}
	}
	
	public void populateMatchId(PrintWriter print_writer,String viz_scene, Match match, String session_selected_broadcaster,List<VariousText> vt) throws InterruptedException, IOException, SAXException, ParserConfigurationException, FactoryConfigurationError
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Select*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			print_writer.println("-1 RENDERER*TREE*$gfx_Full_Frame$Main$Sponsor$Side1$Select_Sponsor*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Select*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side01$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Left$Logo_Grp$Side01$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Right$Logo_Grp$Side01$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type01$HomeTeamNameAll$Txt01"
					+ "*GEOM*TEXT SET " + match.getHomeTeam().getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type01$HomeTeamNameAll$Txt02"
					+ "*GEOM*TEXT SET " + match.getHomeTeam().getTeamName3() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type01$AwayTeamNameAll$Txt01"
					+ "*GEOM*TEXT SET " + match.getAwayTeam().getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type01$AwayTeamNameAll$Txt02"
					+ "*GEOM*TEXT SET " + match.getAwayTeam().getTeamName3() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$MatchID$BaseGrp$HomeTeam$Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$MatchID$BaseGrp$AwayTeam$Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + match.getAwayTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Left$Logo_Grp$Side01$Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Right$Logo_Grp$Side01$Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + match.getAwayTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$MatchID$DataAll$Txt"
					+ "*GEOM*TEXT SET vs\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Info_Grp$Txt"
					+ "*GEOM*TEXT SET " + match.getMatchIdent() + "\0");
			
			for(VariousText vartext : vt) {
				if(vartext.getVariousType().equalsIgnoreCase("MatchIdentFooter") && vartext.getUseThis().toUpperCase().equalsIgnoreCase(KabaddiUtil.YES)) {
					print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side01$Txt"
							+ "*GEOM*TEXT SET " + vartext.getVariousText() + "\0");
				}else if(vartext.getVariousType().equalsIgnoreCase("MatchIdentFooter") && vartext.getUseThis().toUpperCase().equalsIgnoreCase(KabaddiUtil.NO)) {
					print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side01$Txt"
							+ "*GEOM*TEXT SET " + match.getVenueName().toUpperCase() + "\0");
				}
			}
		}
	}
	public void populateFFScoreLine(PrintWriter print_writer,String viz_scene, Match match, String session_selected_broadcaster,List<VariousText> vt) throws InterruptedException, IOException, SAXException, ParserConfigurationException, FactoryConfigurationError
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Select*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			print_writer.println("-1 RENDERER*TREE*$gfx_Full_Frame$Main$Sponsor$Side1$Select_Sponsor*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Select*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side01$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Left$Logo_Grp$Side01$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Right$Logo_Grp$Side01$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type01$HomeTeamNameAll$Txt01"
					+ "*GEOM*TEXT SET " + match.getHomeTeam().getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type01$HomeTeamNameAll$Txt02"
					+ "*GEOM*TEXT SET " + match.getHomeTeam().getTeamName3() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type01$AwayTeamNameAll$Txt01"
					+ "*GEOM*TEXT SET " + match.getAwayTeam().getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type01$AwayTeamNameAll$Txt02"
					+ "*GEOM*TEXT SET " + match.getAwayTeam().getTeamName3() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$MatchID$BaseGrp$HomeTeam$Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$MatchID$BaseGrp$AwayTeam$Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + match.getAwayTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Left$Logo_Grp$Side01$Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Right$Logo_Grp$Side01$Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + match.getAwayTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$MatchID$DataAll$Txt"
					+ "*GEOM*TEXT SET " + match.getHomeTeamScore() + "-" + match.getAwayTeamScore() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Info_Grp$Txt"
					+ "*GEOM*TEXT SET " + match.getMatchIdent() + "\0");
			
			if(match.getClock().getMatchHalves().equalsIgnoreCase(KabaddiUtil.FIRST)) {
				print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side01$Txt"
						+ "*GEOM*TEXT SET FIRST HALF\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase(KabaddiUtil.SECOND)) {
				print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side01$Txt"
						+ "*GEOM*TEXT SET SECOND HALF\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("extra1")) {
				print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side01$Txt"
						+ "*GEOM*TEXT SET TIE BREAKER\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("extra2")) {
				print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side01$Txt"
						+ "*GEOM*TEXT SET GOLDEN RAID\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("half")) {
				print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side01$Txt"
						+ "*GEOM*TEXT SET HALF TIME\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("full")) {
				print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side01$Txt"
						+ "*GEOM*TEXT SET FULL TIME\0");
			}
		}
	}
	public void populateFFMatchPromo(PrintWriter print_writer,String viz_scene,String withOrWithoutTime, Fixture fixture, Match match, String session_selected_broadcaster, List<Ground> ground) 
			throws InterruptedException, IOException, SAXException, ParserConfigurationException, FactoryConfigurationError
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			
			String Date = "",name = "";
			
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Select*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			print_writer.println("-1 RENDERER*TREE*$gfx_Full_Frame$Main$Sponsor$Side1$Select_Sponsor*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Select*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side01$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Left$Logo_Grp$Side01$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Right$Logo_Grp$Side01$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type01$HomeTeamNameAll$Txt01"
					+ "*GEOM*TEXT SET " + fixture.getHome_Team().getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type01$HomeTeamNameAll$Txt02"
					+ "*GEOM*TEXT SET " + fixture.getHome_Team().getTeamName3() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type01$AwayTeamNameAll$Txt01"
					+ "*GEOM*TEXT SET " + fixture.getAway_Team().getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type01$AwayTeamNameAll$Txt02"
					+ "*GEOM*TEXT SET " + fixture.getAway_Team().getTeamName3() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$MatchID$BaseGrp$HomeTeam$Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + fixture.getHome_Team().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$MatchID$BaseGrp$AwayTeam$Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + fixture.getAway_Team().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Left$Logo_Grp$Side01$Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + fixture.getHome_Team().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Right$Logo_Grp$Side01$Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + fixture.getAway_Team().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$MatchID$DataAll$Txt"
					+ "*GEOM*TEXT SET vs\0");
			
			if(fixture.getMatchnumber() <= 9) {
				name = "MATCH " + fixture.getMatchnumber();
			}else {
				name = fixture.getMatchfilename();
			}
			
			
			
//			print_writer.println("-1 RENDERER*TREE*$gfx_Full_Frame$Main$Footer$Side1$Select_FooterType$ThreeLine$FooterGrp$txt_Footer*GEOM*TEXT SET " + 
//					"LIVE FROM " + ground.get(fixture.getVenue()-1).getFullname() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side01$Txt"
					+ "*GEOM*TEXT SET " + ground.get(fixture.getVenue()-1).getFullname() + "\0");
			
			Calendar cal = Calendar.getInstance();
			cal.add(Calendar.DATE, +1);
			Date =  new SimpleDateFormat("dd-MM-yyyy").format(cal.getTime());
			if(fixture.getDate().equalsIgnoreCase(Date)) {
				if(withOrWithoutTime.equalsIgnoreCase("WITHOUT_TIME")) {
					print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Info_Grp$Txt"
							+ "*GEOM*TEXT SET " + name + " - " + "TOMORROW" + "\0");
				}else if(withOrWithoutTime.equalsIgnoreCase("WITH_TIME")){
					print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Info_Grp$Txt"
							+ "*GEOM*TEXT SET " + name + " - " + "TOMORROW AT " + fixture.getTime() + "\0");
				}
			}else {
				cal.add(Calendar.DATE, -1);
				Date =  new SimpleDateFormat("dd-MM-yyyy").format(cal.getTime());
				if(fixture.getDate().equalsIgnoreCase(Date)) {
					if(withOrWithoutTime.equalsIgnoreCase("WITHOUT_TIME")) {
						print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Info_Grp$Txt"
								+ "*GEOM*TEXT SET " + name + " - " + "COMING UP NEXT" + "\0");
					}else if(withOrWithoutTime.equalsIgnoreCase("WITH_TIME")){
						print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Info_Grp$Txt"
								+ "*GEOM*TEXT SET " + name + " - " + "COMING UP AT " + fixture.getTime() + "\0");
					}
				}else {
					if(withOrWithoutTime.equalsIgnoreCase("WITHOUT_TIME")) {
						print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Info_Grp$Txt"
								+ "*GEOM*TEXT SET " + name + " - " + KabaddiFunctions.ordinal(Integer.valueOf(fixture.getDate().split("-")[0].replaceFirst("0", ""))) + " " + 
								Month.of(Integer.valueOf(fixture.getDate().split("-")[1])) + "\0");
					}else if(withOrWithoutTime.equalsIgnoreCase("WITH_TIME")){
						print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Info_Grp$Txt"
								+ "*GEOM*TEXT SET " + name + " - " + KabaddiFunctions.ordinal(Integer.valueOf(fixture.getDate().split("-")[0].replaceFirst("0", ""))) + " " + 
								Month.of(Integer.valueOf(fixture.getDate().split("-")[1])) + " AT " + fixture.getTime() + "\0");
						
					}
				}
			}
		}
	}
	public void populateLtTodayTopPerformer(PrintWriter print_writer,String viz_scene, String whichType, Match match, KabaddiService kabaddiService, Configurations config, int whichSide) throws StreamReadException, DatabindException, IOException {
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			PlayerInfo playerInfo = new PlayerInfo();
			playerInfo = new ObjectMapper().readValue(new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.SOURCE_DIRECTORY + "playerinfo" + 
					KabaddiUtil.JSON_EXTENSION), PlayerInfo.class);
			Team team = null;
			switch(whichType.toUpperCase()) {
			case "RAIDER":
				team = null;
				for(int i=0; i<3; i++) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_LeaderBoard$TopLine$Side" + whichSide + "$" + (i+1) + "$txt_Rank"
							+ "*GEOM*TEXT SET " + (i+1) + " \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_LeaderBoard$TopLine$Side" + whichSide + "$" + (i+1) + "$txt_Value"
							+ "*GEOM*TEXT SET " + playerInfo.getRaiderStat().get(i).getRaidPoints()+" PTS" + " \0");
					for(Player plyr : kabaddiService.getAllPlayer()) {
						if(Integer.parseInt(plyr.getPlayerAPIId()) == playerInfo.getRaiderStat().get(i).getRaiderId()) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_LeaderBoard$TopLine$Side" + whichSide + "$" + (i+1) + "$txt_Name"
									+ "*GEOM*TEXT SET " + plyr.getTicker_name() + " \0");
							for(Team tm : kabaddiService.getTeams()) {
								if(tm.getTeamId() == plyr.getTeamId()) {
									team = tm;
									break;
								}
							}
							if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_LeaderBoard$TopLine$Side" + whichSide + "$" + (i+1) + "$img_Player"
										+ "*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() + "\\\\" + plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
							} else {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_LeaderBoard$TopLine$Side" + whichSide + "$" + (i+1) + "$img_Player"
										+ "*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge()  + "\\\\" + 
										plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION+ " \0");
							}
							break;
						}
					}
				}
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_LeaderBoard$Subline$Side" + whichSide + "$txt_Info*GEOM*TEXT SET TODAY - TOP RAIDERS \0");
				break;
			case "DEFENDER":
				team = null;
				for(int i=0; i<3; i++) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_LeaderBoard$TopLine$Side" + whichSide + "$" + (i+1) + "$txt_Rank"
							+ "*GEOM*TEXT SET " + (i+1) + " \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_LeaderBoard$TopLine$Side" + whichSide + "$" + (i+1) + "$txt_Value"
							+ "*GEOM*TEXT SET " + playerInfo.getDefenderStat().get(i).getTacklePoints()+" PTS" + " \0");
					
					for(Player plyr : kabaddiService.getAllPlayer()) {
						if(Integer.parseInt(plyr.getPlayerAPIId()) == playerInfo.getDefenderStat().get(i).getDefenderId()) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_LeaderBoard$TopLine$Side" + whichSide + "$" + (i+1) + "$txt_Name"
									+ "*GEOM*TEXT SET " + plyr.getFirstname() + " \0");
							for(Team tm : kabaddiService.getTeams()) {
								if(tm.getTeamId() == plyr.getTeamId()) {
									team = tm;
									break;
								}
							}
							if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_LeaderBoard$TopLine$Side" + whichSide + "$" + (i+1) + "$img_Player"
										+ "*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() + "\\\\" + plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
							} else {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_LeaderBoard$TopLine$Side" + whichSide + "$" + (i+1) + "$img_Player"
										+ "*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge()  + "\\\\" + 
										plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION+ " \0");
							}
							break;
						}
					}
				}
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_LeaderBoard$Subline$Side" + whichSide + "$txt_Info*GEOM*TEXT SET TODAY - TOP DEFENDERS \0");
				break;
			}
		}
	}
	public void populateLtLeaderBoard(PrintWriter print_writer,List<PlayerPreMatchData> playerPreMatchData,String viz_scene, String whichType, Match match, KabaddiService kabaddiService, Configurations config, int whichSide) {
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			//List<PlayerPreMatchData> playerPreMatchDataList =  KabaddiFunctions.getPlayerPreMatchData(match, kabaddiService);
			List<PlayerPreMatchData> pastAndCurrData = KabaddiFunctions.getPastAndCurrentMatchData(playerPreMatchData, match, kabaddiService);
			
			Team team = null;
			switch(whichType.toUpperCase()) {
			case "RAIDER":
				team = null;
				Collections.sort(pastAndCurrData, new KabaddiFunctions.raidPointComparator());
				for(int i=0; i<3; i++) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_LeaderBoard$TopLine$Side" + whichSide + "$" + (i+1) + "$txt_Rank"
							+ "*GEOM*TEXT SET " + (i+1) + " \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_LeaderBoard$TopLine$Side" + whichSide + "$" + (i+1) + "$txt_Name"
							+ "*GEOM*TEXT SET " + pastAndCurrData.get(i).getPlayer().getTicker_name() + " \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_LeaderBoard$TopLine$Side" + whichSide + "$" + (i+1) + "$txt_Value"
							+ "*GEOM*TEXT SET " + pastAndCurrData.get(i).getTotalRaidPoints() +" PTS"+ " \0");
					
					for(Team tm : kabaddiService.getTeams()) {
						if(Integer.valueOf(tm.getTeamApiId()) == pastAndCurrData.get(i).getTeamId()) {
							team = tm;
							break;
						}
					}
					
					if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_LeaderBoard$TopLine$Side" + whichSide + "$" + (i+1) + "$img_Player"
								+ "*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() + "\\\\" + pastAndCurrData.get(i).getPlayer().getPhoto() 
								+ KabaddiUtil.PNG_EXTENSION + " \0");
					} else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_LeaderBoard$TopLine$Side" + whichSide + "$" + (i+1) + "$img_Player"
								+ "*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge()  + "\\\\" + 
								pastAndCurrData.get(i).getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION+ " \0");
					}
				}
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_LeaderBoard$Subline$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " 
						+ match.getTournament() + " - " + "TOP RAIDERS" + " \0");
				break;
			case "DEFENDER":
				team = null;
				Collections.sort(pastAndCurrData, new KabaddiFunctions.tacklePointComparator());
				for(int i=0; i<3; i++) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_LeaderBoard$TopLine$Side" + whichSide + "$" + (i+1) + "$txt_Rank"
							+ "*GEOM*TEXT SET " + (i+1) + " \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_LeaderBoard$TopLine$Side" + whichSide + "$" + (i+1) + "$txt_Name"
							+ "*GEOM*TEXT SET " + pastAndCurrData.get(i).getPlayer().getFirstname() + " \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_LeaderBoard$TopLine$Side" + whichSide + "$" + (i+1) + "$txt_Value"
							+ "*GEOM*TEXT SET " + pastAndCurrData.get(i).getTotalTacklePoints() +" PTS" + " \0");
					
					for(Team tm : kabaddiService.getTeams()) {
						if(Integer.valueOf(tm.getTeamApiId()) == pastAndCurrData.get(i).getTeamId()) {
							team = tm;
							break;
						}
					}
					
					if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_LeaderBoard$TopLine$Side" + whichSide + "$" + (i+1) + "$img_Player"
								+ "*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() + "\\\\" + pastAndCurrData.get(i).getPlayer().getPhoto() 
								+ KabaddiUtil.PNG_EXTENSION + " \0");
					} else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_LeaderBoard$TopLine$Side" + whichSide + "$" + (i+1) + "$img_Player"
								+ "*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge()  + "\\\\" + 
								pastAndCurrData.get(i).getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION+ " \0");
					}
				}
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_LeaderBoard$Subline$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " 
						+ match.getTournament() + " - " + "TOP DEFENDERS" + " \0");
				break;
			}
		}
	}
	@SuppressWarnings("unused")
	public void populatePointsTable(PrintWriter print_writer, String viz_scene, String which_type, List<LeagueTeam> pointsTable, Match match, KabaddiService kabaddiService,int whichSide) {
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			String cont = "";
			int omo = 0;
			int row = 1;
			
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Select*FUNCTION*Omo*vis_con SET " + "5" + "\0");
			print_writer.println("-1 RENDERER*TREE*$gfx_Full_Frame$Main$Sponsor$Side1$Select_Sponsor*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side0" + whichSide + "$Header$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side0" + whichSide + "$Select*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Left$Logo_Grp$Side0" + whichSide + "$Select*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Right$Logo_Grp$Side0" + whichSide + "$Select*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side0" + whichSide + "$Header$Type02$Txt01"
					+ "*GEOM*TEXT SET LEAGUE\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side0" + whichSide + "$Header$Type02$Txt02"
					+ "*GEOM*TEXT SET STANDINGS\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side0" + whichSide + "$Info_Grp$Txt"
					+ "*GEOM*TEXT SET \0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side0" + whichSide + "$Header$Type02$Logo*TEXTURE*IMAGE SET "+ logo_path + 
					"EVENT" + "\0");
			
			for(LeagueTeam table : pointsTable) {
				row++;
				
				if(which_type.equalsIgnoreCase("highlight")) {
					if(table.getTeamName().equalsIgnoreCase(match.getHomeTeam().getTeamBadge()) || 
							table.getTeamName().equalsIgnoreCase(match.getAwayTeam().getTeamBadge())){
						cont = "$Highlight";
						omo = 1;
					}else {
						cont = "$Dehighlight";
						omo = 0;
					}
				}
				else if(which_type.equalsIgnoreCase("dehighlight")) {
					cont = "$Dehighlight";
					omo = 0;
				}
				
//				print_writer.println("-1 RENDERER*TREE*$gfx_Full_Frame$AllGraphics$Side" + whichSide + "$gfx_Standings$Rows$" + row + "$Select_Highlight"
//						+ "*FUNCTION*Omo*vis_con SET " + omo + "\0");
				
				if(table.getQualifiedStatus().trim().equalsIgnoreCase("Q")) {
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + whichSide + "$Standings$DataAll$Details$"+row+"$Txt01*GEOM*TEXT SET " + 
							"Q" + "\0");
				}else {
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + whichSide + "$Standings$DataAll$Details$"+row+"$Txt01*GEOM*TEXT SET " + 
							(row-1) + "\0");
				}
				
				for(Team tm : kabaddiService.getTeams()) {
					if(tm.getTeamBadge().equalsIgnoreCase(table.getTeamName())) {
						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + whichSide + "$Standings$DataAll$Details$"+row+"$Name*GEOM*TEXT SET " + 
								tm.getTeamName4() + "\0");
					}
				}
				
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + whichSide + "$Standings$DataAll$Details$"+row+"$Txt02*GEOM*TEXT SET " + 
						table.getPlayed() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + whichSide + "$Standings$DataAll$Details$"+row+"$Txt03*GEOM*TEXT SET " + 
						table.getWon() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + whichSide + "$Standings$DataAll$Details$"+row+"$Txt04*GEOM*TEXT SET " + 
						table.getLost() + "\0");
//				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + whichSide + "$Standings$DataAll$Details$"+row+"$Txt05*GEOM*TEXT SET " + 
//						table.getDrawn() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + whichSide + "$Standings$DataAll$Details$"+row+"$Txt05*GEOM*TEXT SET " + 
						table.getGD() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + whichSide + "$Standings$DataAll$Details$"+row+"$Txt06*GEOM*TEXT SET " + 
						table.getPoints() + "\0");
			}
		}
	}
	public void populateTodayTopPerformer(PrintWriter print_writer,String viz_scene, String whichType, Match match, KabaddiService kabaddiService, Configurations config) throws StreamReadException, DatabindException, IOException {
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			Team team =null;
			PlayerInfo playerInfo = new PlayerInfo();
			playerInfo = new ObjectMapper().readValue(new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.SOURCE_DIRECTORY + "playerinfo" + 
					KabaddiUtil.JSON_EXTENSION), PlayerInfo.class);
			
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Select*FUNCTION*Omo*vis_con SET " + "6" + "\0");
			print_writer.println("-1 RENDERER*TREE*$gfx_Full_Frame$Main$Sponsor$Side1$Select_Sponsor*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side01$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Left$Logo_Grp$Side01$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Right$Logo_Grp$Side01$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Left$Logo_Grp$Side01$Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + "EVENT" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Right$Logo_Grp$Side01$Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + "EVENT" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type02$Logo*TEXTURE*IMAGE SET "+ logo_path + 
					"EVENT" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Info_Grp$Txt"
					+ "*GEOM*TEXT SET " + match.getTournament().toUpperCase() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side01$Txt"
					+ "*GEOM*TEXT SET " + "TODAY" + "\0");
			
			switch(whichType.toUpperCase()) {
			case "RAIDER":
				print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type02$Txt01"
						+ "*GEOM*TEXT SET " + "TOP" + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type02$Txt02"
						+ "*GEOM*TEXT SET " + "RAIDERS" + "\0");
				
				for(int i=0; i<3; i++) {
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$2Data$Txt02"
							+ "*GEOM*TEXT SET " + "RAID POINTS" + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$2Data$Txt04"
							+ "*GEOM*TEXT SET " + "RAID SR" + "\0");
					
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$2Data$Txt01"
							+ "*GEOM*TEXT SET " + (i+1) + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$Select"
							+ "*FUNCTION*Omo*vis_con SET 0\0");
					
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + 
							"$2Data$Txt03*GEOM*TEXT SET " + playerInfo.getRaiderStat().get(i).getRaidPoints() + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$"
							+ (i+1) + "$2Data$Txt05*GEOM*TEXT SET " + playerInfo.getRaiderStat().get(i).getRaidSR() + "\0");
					
					for(Player plyr : kabaddiService.getAllPlayer()) {
						if(Integer.parseInt(plyr.getPlayerAPIId()) == playerInfo.getRaiderStat().get(i).getRaiderId()) {
							if(plyr.getSurname() != null) {
								print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$2Data$Name01"
										+ "*GEOM*TEXT SET " + plyr.getFirstname() + "\0");
								print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$2Data$Name02"
										+ "*GEOM*TEXT SET " + plyr.getSurname() + "\0");
							}else {
								print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$2Data$Name01"
										+ "*GEOM*TEXT SET " + "" + "\0");
								print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$2Data$Name02"
										+ "*GEOM*TEXT SET " + plyr.getFirstname() + "\0");
							}
							for(Team tm : kabaddiService.getTeams()) {
								if(tm.getTeamId() == plyr.getTeamId()) {
									team = tm;
									break;
								}
							}
							if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
								print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$"+(i+1)+"$2Data$img"
										+ "*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() + "\\\\" +plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
							} else {
								print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$"+(i+1)+"$2Data$img"
										+ "*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge()  + "\\\\" + 
										plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
							}
							break;
						}
					}
				}
				break;
			case "DEFENDER":
				print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type02$Txt01"
						+ "*GEOM*TEXT SET " + "TOP" + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type02$Txt02"
						+ "*GEOM*TEXT SET " + "DEFENDERS" + "\0");
				
				for(int i=0; i<3; i++) {
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$2Data$Txt02"
							+ "*GEOM*TEXT SET " + "TACKLE POINTS" + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$2Data$Txt04"
							+ "*GEOM*TEXT SET " + "TACKLE SR" + "\0");
					
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$2Data$Txt01"
							+ "*GEOM*TEXT SET " + (i+1) + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$Select"
							+ "*FUNCTION*Omo*vis_con SET 0\0");
					
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + 
							"$2Data$Txt03*GEOM*TEXT SET " + playerInfo.getDefenderStat().get(i).getTacklePoints() + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$"
							+ (i+1) + "$2Data$Txt05*GEOM*TEXT SET " + playerInfo.getDefenderStat().get(i).getTackleSR() + "\0");
					
					for(Player plyr : kabaddiService.getAllPlayer()) {
						if(Integer.parseInt(plyr.getPlayerAPIId()) == playerInfo.getDefenderStat().get(i).getDefenderId()) {
							if(plyr.getSurname() != null) {
								print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$2Data$Name01"
										+ "*GEOM*TEXT SET " + plyr.getFirstname() + "\0");
								print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$2Data$Name02"
										+ "*GEOM*TEXT SET " + plyr.getSurname() + "\0");
							}else {
								print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$2Data$Name01"
										+ "*GEOM*TEXT SET " + "" + "\0");
								print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$2Data$Name02"
										+ "*GEOM*TEXT SET " + plyr.getFirstname() + "\0");
							}
							for(Team tm : kabaddiService.getTeams()) {
								if(tm.getTeamId() == plyr.getTeamId()) {
									team = tm;
									break;
								}
							}
							if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
								print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$"+(i+1)+"$2Data$img"
										+ "*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() + "\\\\" + plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
							} else {
								print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$"+(i+1)+"$2Data$img"
										+ "*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge()  + "\\\\" + 
										plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
							}
							break;
						}
					}
				}
				
				break;
			}
		}
	}
	public void populateLeaderBoard(PrintWriter print_writer,List<PlayerPreMatchData> playerPreMatchData,String viz_scene, String whichType, Match match, KabaddiService kabaddiService, Configurations config) throws InterruptedException {
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			int row = 0;
					
			//List<PlayerPreMatchData> playerPreMatchDataList =  KabaddiFunctions.getPlayerPreMatchData(match, kabaddiService);
			List<PlayerPreMatchData> pastAndCurrData = KabaddiFunctions.getPastAndCurrentMatchData(playerPreMatchData, match, kabaddiService);
			
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Select*FUNCTION*Omo*vis_con SET " + "6" + "\0");
			print_writer.println("-1 RENDERER*TREE*$gfx_Full_Frame$Main$Sponsor$Side1$Select_Sponsor*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side01$Select*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Left$Logo_Grp$Side01$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Right$Logo_Grp$Side01$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Left$Logo_Grp$Side01$Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + "EVENT" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Right$Logo_Grp$Side01$Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + "EVENT" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type02$Logo*TEXTURE*IMAGE SET "+ logo_path + 
					"EVENT" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Info_Grp$Txt"
					+ "*GEOM*TEXT SET " + match.getTournament().toUpperCase() + "\0");
				
			Team team = null;
			
			switch(whichType.toUpperCase()) {
			case "RAIDER":
				print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type02$Txt01"
						+ "*GEOM*TEXT SET " + "TOP" + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type02$Txt02"
						+ "*GEOM*TEXT SET " + "RAIDERS" + "\0");
				
				Collections.sort(pastAndCurrData, new KabaddiFunctions.raidPointComparator());
				
				for(int i=0; i<3; i++) {
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$3Data$Txt02"
							+ "*GEOM*TEXT SET " + "RAID POINTS" + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$3Data$Txt04"
							+ "*GEOM*TEXT SET " + "RAID SR" + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + 
							"$Txt06*GEOM*TEXT SET HIGH 5s\0");
					
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$3Data$Txt01"
							+ "*GEOM*TEXT SET " + (i+1) + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$Select"
							+ "*FUNCTION*Omo*vis_con SET 1\0");
					
					if(pastAndCurrData.get(i).getPlayer().getSurname() != null) {
						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$3Data$Name01"
								+ "*GEOM*TEXT SET " + pastAndCurrData.get(i).getPlayer().getFirstname() + "\0");
						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$3Data$Name02"
								+ "*GEOM*TEXT SET " + pastAndCurrData.get(i).getPlayer().getSurname() + "\0");
					}else {
						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$3Data$Name01"
								+ "*GEOM*TEXT SET " + "" + "\0");
						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$3Data$Name02"
								+ "*GEOM*TEXT SET " + pastAndCurrData.get(i).getPlayer().getFirstname() + "\0");
					}
					for(Team tm : kabaddiService.getTeams()) {
						if(Integer.valueOf(tm.getTeamApiId()) == pastAndCurrData.get(i).getTeamId()) {
							team = tm;
							break;
						}
					}
					if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$"+(i+1)+"$3Data$img"
								+ "*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() + "\\\\" + pastAndCurrData.get(i).getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
					} else {
						if (!new File("\\\\" + config.getIpAddress() + "\\c\\Images\\UPKL\\Photos\\" + team.getTeamBadge() + "\\\\" + pastAndCurrData.get(i).getPlayer().getPhoto() + 
								KabaddiUtil.PNG_EXTENSION).exists()) {
							
						}
						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$"+(i+1)+"$3Data$img"
								+ "*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge()  + "\\\\" + 
								pastAndCurrData.get(i).getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
					}
					
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + 
							"$3Data$Txt03*GEOM*TEXT SET " + pastAndCurrData.get(i).getTotalRaidPoints() + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + 
							"$3Data$Txt07*GEOM*TEXT SET " + pastAndCurrData.get(i).getHighFive() + "\0");
					
					if(pastAndCurrData.get(i).getTotalRaids() > 0) {
						double sr_val = (((double)pastAndCurrData.get(i).getTotalRaidPoints() / (double)pastAndCurrData.get(i).getTotalRaids()) * 100);
						
						if(sr_val > 0) {
							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$"
									+ (i+1) + "$3Data$Txt05*GEOM*TEXT SET " + (int)sr_val + "\0");
						}else {
							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$"
									+ (i+1) + "$3Data$Txt05*GEOM*TEXT SET " + "-" + "\0");
						}
					}else {
						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$"
								+ (i+1) + "$3Data$Txt05*GEOM*TEXT SET " + "-" + "\0");
					}
				}
				break;
			case "DEFENDER":
				print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type02$Txt01"
						+ "*GEOM*TEXT SET " + "TOP" + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type02$Txt02"
						+ "*GEOM*TEXT SET " + "DEFENDERS" + "\0");
				
				Collections.sort(pastAndCurrData, new KabaddiFunctions.tacklePointComparator());
				for(int i=0; i<3; i++) {
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$3Data$Txt02"
							+ "*GEOM*TEXT SET " + "TACKLE POINTS" + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$3Data$Txt04"
							+ "*GEOM*TEXT SET " + "TACKLE SR" + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + 
							"$Txt06*GEOM*TEXT SET HIGH 5s\0");
					
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$3Data$Txt01"
							+ "*GEOM*TEXT SET " + (i+1) + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$Select"
							+ "*FUNCTION*Omo*vis_con SET 1\0");
					
					if(pastAndCurrData.get(i).getPlayer().getSurname() != null) {
						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$3Data$Name01"
								+ "*GEOM*TEXT SET " + pastAndCurrData.get(i).getPlayer().getFirstname() + "\0");
						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$3Data$Name02"
								+ "*GEOM*TEXT SET " + pastAndCurrData.get(i).getPlayer().getSurname() + "\0");
					}else {
						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$3Data$Name01"
								+ "*GEOM*TEXT SET " + "" + "\0");
						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$3Data$Name02"
								+ "*GEOM*TEXT SET " + pastAndCurrData.get(i).getPlayer().getFirstname() + "\0");
					}
					for(Team tm : kabaddiService.getTeams()) {
						if(Integer.valueOf(tm.getTeamApiId()) == pastAndCurrData.get(i).getTeamId()) {
							team = tm;
							break;
						}
					}
					if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$"+(i+1)+"$3Data$img"
								+ "*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() + "\\\\" + pastAndCurrData.get(i).getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
					} else {
						if (!new File("\\\\" + config.getIpAddress() + "\\c\\Images\\UPKL\\Photos\\" + team.getTeamBadge() + "\\\\" + pastAndCurrData.get(i).getPlayer().getPhoto() + 
								KabaddiUtil.PNG_EXTENSION).exists()) {
							
						}
						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$"+(i+1)+"$3Data$img"
								+ "*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge()  + "\\\\" + 
								pastAndCurrData.get(i).getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
					}
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$"+(i+1)+"$3Data$Txt03"
							+ "*GEOM*TEXT SET " + pastAndCurrData.get(i).getTotalTacklePoints() + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + 
							"$3Data$Txt07*GEOM*TEXT SET " + pastAndCurrData.get(i).getHighFive() + "\0");
					
					if(pastAndCurrData.get(i).getTotalTackles() > 0) {
						double sr_val = (((double)pastAndCurrData.get(i).getTotalTacklePoints() / (double)pastAndCurrData.get(i).getTotalTackles()) * 100);
						
						if(sr_val > 0) {
							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$"
									+ (i+1) + "$3Data$Txt05*GEOM*TEXT SET " + (int)sr_val + "\0");
						}else {
							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$"
									+ (i+1) + "$3Data$Txt05*GEOM*TEXT SET " + "-" + "\0");
						}
					}else {
						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$"
								+ (i+1) + "$3Data$Txt05*GEOM*TEXT SET " + "-" + "\0");
					}
				}
				
				break;
			case "ALL_ROUNDER":
				team = null;
				row = 0;
				
				print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type02$Txt01"
						+ "*GEOM*TEXT SET " + "TOP" + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type02$Txt02"
						+ "*GEOM*TEXT SET " + "ALL ROUNDER" + "\0");
				
				Collections.sort(pastAndCurrData, new KabaddiFunctions.TotalPointComparator());
				for(PlayerPreMatchData data : pastAndCurrData) {
					row = row + 1;
					
					if(row <= 3) {
						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + row + "$3Data$Txt02"
								+ "*GEOM*TEXT SET " + "RAID POINTS" + "\0");
						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + row + "$3Data$Txt04"
								+ "*GEOM*TEXT SET " + "TACKLE POINTS" + "\0");
						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + row + 
								"$Txt06*GEOM*TEXT SET HIGH 5s\0");
						
						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + row + "$3Data$Txt01"
								+ "*GEOM*TEXT SET " + row + "\0");
						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + row + "$3Data$Select"
								+ "*FUNCTION*Omo*vis_con SET 1\0");
						
						if(data.getPlayer().getSurname() != null) {
							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + row + "$3Data$Name01"
									+ "*GEOM*TEXT SET " + data.getPlayer().getFirstname() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + row + "$3Data$Name02"
									+ "*GEOM*TEXT SET " + data.getPlayer().getSurname() + "\0");
						}else {
							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + row + "$3Data$Name01"
									+ "*GEOM*TEXT SET " + "" + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + row + "$3Data$Name02"
									+ "*GEOM*TEXT SET " + data.getPlayer().getFirstname() + "\0");
						}
						
						team = kabaddiService.getTeams().stream().filter(tms -> Integer.valueOf(tms.getTeamApiId()) == data.getTeamId()).findAny().orElse(null);
						
						if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + row + "$3Data$img"
									+ "*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() + "\\\\" + data.getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
						} else {
							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + row + "$3Data$img"
									+ "*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge()  + "\\\\" + data.getPlayer().getPhoto() + 
									KabaddiUtil.PNG_EXTENSION + " \0");
						}
						
						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + row + "$3Data$Txt03"
								+ "*GEOM*TEXT SET " + data.getTotalRaidPoints() + "\0");
						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$"
								+ row + "$3Data$Txt05*GEOM*TEXT SET " + data.getTotalTacklePoints() + "\0");
						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + row + 
								"$3Data$Txt07*GEOM*TEXT SET " + data.getHighFive() + "\0");
						
					}
				}
				break;	
			}
		}
	}

	@SuppressWarnings("unused")
	public void populateFFMatchStats(PrintWriter print_writer,String viz_scene, Match match, Configurations config) throws InterruptedException, IOException, SAXException, ParserConfigurationException, FactoryConfigurationError
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			boolean homeCaptainFound=false, awayCaptainFound = false;
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Select*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side01$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			print_writer.println("-1 RENDERER*TREE*$gfx_Full_Frame$Main$Footer$Side1$Select_FooterType*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			print_writer.println("-1 RENDERER*TREE*$gfx_Full_Frame$Main$Sponsor$Side1$Select_Sponsor*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Left$Logo_Grp$Side01$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Right$Logo_Grp$Side01$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type01$HomeTeamNameAll$Txt01"
					+ "*GEOM*TEXT SET " + match.getHomeTeam().getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type01$HomeTeamNameAll$Txt02"
					+ "*GEOM*TEXT SET " + match.getHomeTeam().getTeamName3() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type01$AwayTeamNameAll$Txt01"
					+ "*GEOM*TEXT SET " + match.getAwayTeam().getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type01$AwayTeamNameAll$Txt02"
					+ "*GEOM*TEXT SET " + match.getAwayTeam().getTeamName3() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Info_Grp$Txt"
					+ "*GEOM*TEXT SET " + match.getMatchIdent() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Global_Stats$BaseGrp$HomeTeam$Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Global_Stats$BaseGrp$AwayTeam$Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + match.getAwayTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Left$Logo_Grp$Side01$Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Right$Logo_Grp$Side01$Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + match.getAwayTeam().getTeamBadge() + "\0");
			
			
			if(match.getClock().getMatchHalves().equalsIgnoreCase(KabaddiUtil.FIRST)) {
				print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side01$Txt"
						+ "*GEOM*TEXT SET " + "FIRST HALF" + "\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase(KabaddiUtil.SECOND)) {
				print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side01$Txt"
						+ "*GEOM*TEXT SET " + "SECOND HALF" + "\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("extra1")) {
				print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side01$Txt"
						+ "*GEOM*TEXT SET " + "TIE BREAKER" + "\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("extra2")) {
				print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side01$Txt"
						+ "*GEOM*TEXT SET " + "GOLDEN RAID" + "\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("half")) {
				print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side01$Txt"
						+ "*GEOM*TEXT SET " + "HALF TIME" + "\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("full")) {
				print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side01$Txt"
						+ "*GEOM*TEXT SET " + "FULL TIME" + "\0");
			}
			
//			print_writer.println("-1 RENDERER*TREE*$gfx_Full_Frame$Main$AllGraphics$Side1$Select_GraphicsType$gfx_GlobalStats$PlayerImageGrp$ImageGrp1$SelectImage"
//					+ "*FUNCTION*Omo*vis_con SET " + "1" + "\0");
//			print_writer.println("-1 RENDERER*TREE*$gfx_Full_Frame$Main$AllGraphics$Side1$Select_GraphicsType$gfx_GlobalStats$PlayerImageGrp$ImageGrp2$SelectImage"
//					+ "*FUNCTION*Omo*vis_con SET " + "1" + "\0");
//			
//			for(Player hs : match.getHomeSquad()) {
//				if(hs.getCaptainGoalKeeper().equalsIgnoreCase(KabaddiUtil.CAPTAIN)) {
//					if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
//						print_writer.println("-1 RENDERER*TREE*$gfx_Full_Frame$Main$AllGraphics$Side1$Select_GraphicsType$gfx_GlobalStats$PlayerImageGrp$ImageGrp1$"
//								+ "img_Player*TEXTURE*IMAGE SET " + photo_path + match.getHomeTeam().getTeamBadge() + "\\\\" + hs.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
//					} else {
//						print_writer.println("-1 RENDERER*TREE*$gfx_Full_Frame$Main$AllGraphics$Side1$Select_GraphicsType$gfx_GlobalStats$PlayerImageGrp$ImageGrp1$"
//								+ "img_Player*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + local_photo_path + match.getHomeTeam().getTeamBadge() + "\\\\" + 
//								hs.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
//					}
//					homeCaptainFound = true;
//					break;
//				}
//			}
//			if(!homeCaptainFound) {
//				for(Player hs : match.getHomeSubstitutes()) {
//					if(hs.getCaptainGoalKeeper().equalsIgnoreCase(KabaddiUtil.CAPTAIN)) {
//						if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
//							print_writer.println("-1 RENDERER*TREE*$gfx_Full_Frame$Main$AllGraphics$Side1$Select_GraphicsType$gfx_GlobalStats$PlayerImageGrp$ImageGrp1$"
//									+ "img_Player*TEXTURE*IMAGE SET " + photo_path + match.getHomeTeam().getTeamBadge() + "\\\\" + hs.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
//						} else {
//							print_writer.println("-1 RENDERER*TREE*$gfx_Full_Frame$Main$AllGraphics$Side1$Select_GraphicsType$gfx_GlobalStats$PlayerImageGrp$ImageGrp1$"
//									+ "img_Player*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + local_photo_path + match.getHomeTeam().getTeamBadge() + "\\\\" + 
//									hs.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
//						}
//						break;
//					}
//				}
//			}
//			
//			for(Player as : match.getAwaySquad()) {
//				if(as.getCaptainGoalKeeper().equalsIgnoreCase(KabaddiUtil.CAPTAIN)) {
//					if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
//						print_writer.println("-1 RENDERER*TREE*$gfx_Full_Frame$Main$AllGraphics$Side1$Select_GraphicsType$gfx_GlobalStats$PlayerImageGrp$ImageGrp2$"
//								+ "img_Player*TEXTURE*IMAGE SET " + photo_path + match.getAwayTeam().getTeamBadge() + "\\\\" + as.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
//					} else {
//						print_writer.println("-1 RENDERER*TREE*$gfx_Full_Frame$Main$AllGraphics$Side1$Select_GraphicsType$gfx_GlobalStats$PlayerImageGrp$ImageGrp2$"
//								+ "img_Player*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + local_photo_path + match.getAwayTeam().getTeamBadge() + "\\\\" + 
//								as.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
//					}
//					awayCaptainFound = true;
//				}
//			}
//			if(!awayCaptainFound) {
//				for(Player as : match.getAwaySubstitutes()) {
//					if(as.getCaptainGoalKeeper().equalsIgnoreCase(KabaddiUtil.CAPTAIN)) {
//						if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
//							print_writer.println("-1 RENDERER*TREE*$gfx_Full_Frame$Main$AllGraphics$Side1$Select_GraphicsType$gfx_GlobalStats$PlayerImageGrp$ImageGrp2$"
//									+ "img_Player*TEXTURE*IMAGE SET " + photo_path + match.getAwayTeam().getTeamBadge() + "\\\\" + as.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
//						} else {
//							print_writer.println("-1 RENDERER*TREE*$gfx_Full_Frame$Main$AllGraphics$Side1$Select_GraphicsType$gfx_GlobalStats$PlayerImageGrp$ImageGrp2$"
//									+ "img_Player*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + local_photo_path + match.getAwayTeam().getTeamBadge() + "\\\\" + 
//									as.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
//						}
//						break;
//					}
//				}
//			}
			
			
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Global_Stats$DataAll$DataAll$Score$Txt"
					+ "*GEOM*TEXT SET " + match.getHomeTeamScore() + "-" + match.getAwayTeamScore() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Global_Stats$DataAll$DataAll$Details$1$StatHead"
					+ "*GEOM*TEXT SET " + "RAID POINTS" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Global_Stats$DataAll$DataAll$Details$2$StatHead"
					+ "*GEOM*TEXT SET " + "TACKLE POINTS" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Global_Stats$DataAll$DataAll$Details$3$StatHead"
					+ "*GEOM*TEXT SET " + "EXTRAS" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Global_Stats$DataAll$DataAll$Details$4$StatHead"
					+ "*GEOM*TEXT SET " + "ALL OUT POINTS" + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Global_Stats$DataAll$DataAll$Details$1$Txt01"
					+ "*GEOM*TEXT SET " + match.getApi_Match().getHomeTeamStats().getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Global_Stats$DataAll$DataAll$Details$2$Txt01"
					+ "*GEOM*TEXT SET " + match.getApi_Match().getHomeTeamStats().getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Global_Stats$DataAll$DataAll$Details$3$Txt01"
					+ "*GEOM*TEXT SET " + match.getApi_Match().getHomeTeamStats().getPoints().get(0).getExtra_points() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Global_Stats$DataAll$DataAll$Details$4$Txt01"
					+ "*GEOM*TEXT SET " + match.getApi_Match().getHomeTeamStats().getPoints().get(0).getAll_out_points() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Global_Stats$DataAll$DataAll$Details$1$Txt02"
					+ "*GEOM*TEXT SET " + match.getApi_Match().getAwayTeamStats().getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Global_Stats$DataAll$DataAll$Details$2$Txt02"
					+ "*GEOM*TEXT SET " + match.getApi_Match().getAwayTeamStats().getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Global_Stats$DataAll$DataAll$Details$3$Txt02"
					+ "*GEOM*TEXT SET " + match.getApi_Match().getAwayTeamStats().getPoints().get(0).getExtra_points() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Global_Stats$DataAll$DataAll$Details$4$Txt02"
					+ "*GEOM*TEXT SET " + match.getApi_Match().getAwayTeamStats().getPoints().get(0).getAll_out_points() + "\0");
			
//			if(match.getClock().getMatchHalves().equalsIgnoreCase(KabaddiUtil.FIRST)) {
//				print_writer.println("-1 RENDERER*TREE*$gfx_Full_Frame$Main$Header$Side1$Select_Header_Type$HeaderType3$txt_SubHead"
//						+ "*GEOM*TEXT SET " + "FIRST HALF" + "\0");
//			}else if(match.getClock().getMatchHalves().equalsIgnoreCase(KabaddiUtil.SECOND)) {
//				print_writer.println("-1 RENDERER*TREE*$gfx_Full_Frame$Main$Header$Side1$Select_Header_Type$HeaderType3$txt_SubHead"
//						+ "*GEOM*TEXT SET " + "SECOND HALF" + "\0");
//			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("extra1")) {
//				print_writer.println("-1 RENDERER*TREE*$gfx_Full_Frame$Main$Header$Side1$Select_Header_Type$HeaderType3$txt_SubHead"
//						+ "*GEOM*TEXT SET " + "ET 1" + "\0");
//			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("extra2")) {
//				print_writer.println("-1 RENDERER*TREE*$gfx_Full_Frame$Main$Header$Side1$Select_Header_Type$HeaderType3$txt_SubHead"
//						+ "*GEOM*TEXT SET " + "ET 2" + "\0");
//			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("half")) {
//				print_writer.println("-1 RENDERER*TREE*$gfx_Full_Frame$Main$Header$Side1$Select_Header_Type$HeaderType3$txt_SubHead"
//						+ "*GEOM*TEXT SET " + "HALF TIME" + "\0");
//			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("full")) {
//				print_writer.println("-1 RENDERER*TREE*$gfx_Full_Frame$Main$Header$Side1$Select_Header_Type$HeaderType3$txt_SubHead"
//						+ "*GEOM*TEXT SET " + "FULL TIME" + "\0");
//			}
		}
	}
	public void populateFFTeams(PrintWriter print_writer,String viz_scene, Match match, KabaddiService kabaddiServices, Configurations config) throws InterruptedException, IOException, SAXException, ParserConfigurationException, FactoryConfigurationError
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			int row = 0;
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Select*FUNCTION*Omo*vis_con SET " + "7" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Left$Logo_Grp$Side01$Select*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Right$Logo_Grp$Side01$Select*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side01$Select*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$gfx_Full_Frame$Main$Sponsor$Side1$Select_Sponsor*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type02$Txt01"
					+ "*GEOM*TEXT SET \0");
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type02$Txt02"
					+ "*GEOM*TEXT SET TEAMS\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Info_Grp$Txt"
					+ "*GEOM*TEXT SET " + match.getTournament() + "\0");
			
			for(Team tm : kabaddiServices.getTeams()) {
				row = row + 1;
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Teams$" + row + "$img*TEXTURE*IMAGE SET "+ logo_path + tm.getTeamBadge() + "\0");
			}
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type02$Logo*TEXTURE*IMAGE SET "+ logo_path + 
					"EVENT" + "\0");
		}
	}
	public void populateFFDoubleTeams(PrintWriter print_writer,String viz_scene, Match match, Configurations config, KabaddiService kabaddiService) throws InterruptedException, IOException, SAXException, ParserConfigurationException, FactoryConfigurationError
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Select*FUNCTION*Omo*vis_con SET " + "4" + "\0");
			print_writer.println("-1 RENDERER*TREE*$gfx_Full_Frame$Main$Sponsor$Side1$Select_Sponsor*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Select*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side01$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Left$Logo_Grp$Side01$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Right$Logo_Grp$Side01$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type01$HomeTeamNameAll$Txt01"
					+ "*GEOM*TEXT SET " + match.getHomeTeam().getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type01$HomeTeamNameAll$Txt02"
					+ "*GEOM*TEXT SET " + match.getHomeTeam().getTeamName3() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type01$AwayTeamNameAll$Txt01"
					+ "*GEOM*TEXT SET " + match.getAwayTeam().getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type01$AwayTeamNameAll$Txt02"
					+ "*GEOM*TEXT SET " + match.getAwayTeam().getTeamName3() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Info_Grp$Txt"
					+ "*GEOM*TEXT SET " + match.getMatchIdent() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Playing7$DataAll$AwayTeam$1" 
					+ "$Header$Txt01*GEOM*TEXT SET \0");
			if(kabaddiService.getStaffs().size() > 0) {
				for(Staff st : kabaddiService.getStaffs()) {
					if(st.getClubId() == match.getHomeTeam().getTeamId()) {
						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Playing7$DataAll$HomeTeam$1" 
								+ "$Header$Txt01*GEOM*TEXT SET " + st.getRole() + ": " + st.getName() + "\0");
					}
					if(st.getClubId() == match.getAwayTeam().getTeamId()) {
						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Playing7$DataAll$AwayTeam$1" 
								+ "$Header$Txt01*GEOM*TEXT SET " + st.getRole() + ": " + st.getName() + "\0");
					}
				}
			}
			
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Playing7$BaseGrp$HomeTeam*ACTIVE SET 1\0");
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Playing7$BaseGrp$AwayTeam*ACTIVE SET 1\0");
	
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Playing7$BaseGrp$HomeTeam$Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Playing7$BaseGrp$AwayTeam$Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + match.getAwayTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Left$Logo_Grp$Side01$Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Right$Logo_Grp$Side01$Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + match.getAwayTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side01$Txt"
					+ "*GEOM*TEXT SET " + "STARTING 7" + "\0");
			
			
			for(int j=1;j<=7;j++) {
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Playing7$DataAll$AwayTeam$" + j 
						+ "*ACTIVE SET 0\0");
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Playing7$DataAll$HomeTeam$" + j 
						+ "*ACTIVE SET 0\0");
			}
			
			for(int i=0;i<=match.getHomeSquad().size()-1;i++) {
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Playing7$DataAll$HomeTeam$" + (i+1) 
						+ "*ACTIVE SET 1\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Playing7$DataAll$HomeTeam$" + (i+1) 
						+ "$Txt01*GEOM*TEXT SET " + match.getHomeSquad().get(i).getJersey_number() + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Playing7$DataAll$HomeTeam$" + (i+1) 
						+ "$Name*GEOM*TEXT SET " + match.getHomeSquad().get(i).getFull_name() + "\0");
				
				if(match.getHomeSquad().get(i).getRole() != null) {
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Playing7$DataAll$HomeTeam$" + (i+1) 
							+ "$Txt02*GEOM*TEXT SET " + match.getHomeSquad().get(i).getRole().toUpperCase() + "\0");
				}else {
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Playing7$DataAll$HomeTeam$" + (i+1) 
							+ "$Txt02*GEOM*TEXT SET " + "" + "\0");
				}

				if(match.getHomeSquad().get(i).getCaptain().equalsIgnoreCase(KabaddiUtil.CAPTAIN)) {
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Playing7$DataAll$HomeTeam$" + (i+1) 
							+ "$Txt03*GEOM*TEXT SET " + "(C)" + "\0");
				}else {
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Playing7$DataAll$HomeTeam$" + (i+1) 
							+ "$Txt03*GEOM*TEXT SET " + "" + "\0");
				}
				
			}
			
			for(int i=0;i<=match.getAwaySquad().size()-1;i++) {
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Playing7$DataAll$AwayTeam$" + (i+1) 
						+ "*ACTIVE SET 1\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Playing7$DataAll$AwayTeam$" + (i+1) 
						+ "$Txt01*GEOM*TEXT SET " + match.getAwaySquad().get(i).getJersey_number() + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Playing7$DataAll$AwayTeam$" + (i+1) 
						+ "$Name*GEOM*TEXT SET " + match.getAwaySquad().get(i).getFull_name() + "\0");
				if(match.getAwaySquad().get(i).getRole() != null) {
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Playing7$DataAll$AwayTeam$" + (i+1) 
							+ "$Txt02*GEOM*TEXT SET " + match.getAwaySquad().get(i).getRole().toUpperCase() + "\0");
				}else {
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Playing7$DataAll$AwayTeam$" + (i+1) 
							+ "$Txt02*GEOM*TEXT SET " + "" + "\0");
				}
				
				if(match.getAwaySquad().get(i).getCaptain().equalsIgnoreCase(KabaddiUtil.CAPTAIN)) {
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Playing7$DataAll$AwayTeam$" + (i+1) 
							+ "$Txt03*GEOM*TEXT SET " + "(C)" + "\0");
				}else {
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Playing7$DataAll$AwayTeam$" + (i+1) 
							+ "$Txt03*GEOM*TEXT SET " + "" + "\0");
				}
			}
		}
	}
	public void populateFFPlayerProfile(PrintWriter print_writer,List<PlayerPreMatchData> playerPreMatchData,String viz_scene, int playerId, String MatchType, String RoleType, Match match, Configurations config, 
			int WhichSide, KabaddiService kabaddiservice) throws InterruptedException, IOException, SAXException, ParserConfigurationException, FactoryConfigurationError
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$Select*FUNCTION*Omo*vis_con SET " + "8" + "\0");
			print_writer.println("-1 RENDERER*TREE*$gfx_Full_Frame$Main$Sponsor$Side1$Select_Sponsor*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side0" + WhichSide + "$Header$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side0" + WhichSide + "$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Left$Logo_Grp$Side0" + WhichSide + "$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Right$Logo_Grp$Side0" + WhichSide + "$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			
			Player player = kabaddiservice.getAllPlayer().stream().filter(plyrs -> plyrs.getPlayerId() == playerId).findAny().orElse(null);
			Team team = kabaddiservice.getTeams().stream().filter(tms -> tms.getTeamId() == player.getTeamId()).findAny().orElse(null);
			
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$3$Txt02"
					+ "*GEOM*TEXT SET \0");
			
			if(player.getSurname() != null) {
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$2$Name01*GEOM*TEXT SET " + player.getFirstname() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$2$Name02*GEOM*TEXT SET " + player.getSurname() + "\0");
			}else {
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$2$Name01*GEOM*TEXT SET " + "" + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$2$Name02*GEOM*TEXT SET " + 
						player.getFirstname() + "\0");
			}
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side0" + WhichSide + "$Header$Type02$HomeTeamNameAll$Txt01"
					+ "*GEOM*TEXT SET " + team.getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side0" + WhichSide + "$Header$Type02$HomeTeamNameAll$Txt02"
							+ "*GEOM*TEXT SET " + team.getTeamName3() + "\0");
					
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side0" + WhichSide + "$Info_Grp$Txt"
							+ "*GEOM*TEXT SET \0");
					
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Left$Logo_Grp$Side0" + WhichSide + "$Logo"
							+ "*TEXTURE*IMAGE SET "+ logo_path + team.getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Right$Logo_Grp$Side0" + WhichSide + "$Logo"
							+ "*TEXTURE*IMAGE SET "+ logo_path + team.getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side0" + WhichSide + "$Header$Type02$Logo*TEXTURE*IMAGE SET "+ logo_path + 
					"EVENT" + "\0");
			
			if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$1$img"
						+ "*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() + "\\\\" + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
			} else {
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$1$img"
					+ "*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge() + "\\\\" + player.getPhoto() + 
						KabaddiUtil.PNG_EXTENSION + " \0");
			}
			
			
			switch (MatchType.toUpperCase()) {
			case "MATCH":
				
				print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side0" + WhichSide + "$Txt"
						+ "*GEOM*TEXT SET " + "THIS MATCH" + "\0");
				
				switch(RoleType.toUpperCase()) {
				case "RAIDER":
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$3$Txt01"
							+ "*GEOM*TEXT SET RAIDER\0");
					
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$4"
							+ "*ACTIVE SET 0\0");
//					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$DataAll$Stat_Grp"
//							+ "*FUNCTION*Grid*num_row SET " + "3" + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$5$Txt01"
							+ "*GEOM*TEXT SET " + "RAIDS"+ "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$6$Txt01"
							+ "*GEOM*TEXT SET " + "RAID POINTS" + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$7$Txt01"
							+ "*GEOM*TEXT SET " + "RAID SR" + "\0");
					
					for(PlayerStats plyrStat : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
						if(plyrStat.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$5$Txt02"
									+ "*GEOM*TEXT SET " + plyrStat.getRaids().get(0).getTotalRaids() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$6$Txt02"
									+ "*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
							if(plyrStat.getRaids().get(0).getTotalRaids() > 0) {
								double sr_val = (((double)plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() / 
										(double)plyrStat.getRaids().get(0).getTotalRaids()) * 100);
								System.out.println(sr_val);
								
								if(sr_val > 0) {
									print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$7$Txt02"
											+ "*GEOM*TEXT SET " + (int)sr_val + "\0");
								}else {
									print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$7$Txt02"
											+ "*GEOM*TEXT SET " + "-" + "\0");
								}
							}else {
								print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$7$Txt02"
										+ "*GEOM*TEXT SET " + "-" + "\0");
							}
						}
					}
					
					for(PlayerStats plyrStat : match.getApi_Match().getAwayTeamStats().getPlayerStats()) {
						if(plyrStat.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$5$Txt02"
									+ "*GEOM*TEXT SET " + plyrStat.getRaids().get(0).getTotalRaids() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$6$Txt02"
									+ "*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
							if(plyrStat.getRaids().get(0).getTotalRaids() > 0) {
								double sr_val = (((double)plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() / 
										(double)plyrStat.getRaids().get(0).getTotalRaids()) * 100);
								
								if(sr_val > 0) {
									print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$7$Txt02"
											+ "*GEOM*TEXT SET " + (int)sr_val + "\0");
								}else {
									print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$7$Txt02"
											+ "*GEOM*TEXT SET " + "-" + "\0");
								}
							}else {
								print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$7$Txt02"
										+ "*GEOM*TEXT SET " + "-" + "\0");
							}
						}
					}
					break;
				case "DEFENDER":
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$3$Txt01"
							+ "*GEOM*TEXT SET DEFENDER\0");
					
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$4"
							+ "*ACTIVE SET 0\0");
//					print_writer.println("-1 RENDERER*TREE*$gfx_Side_Full_Frame$AllGraphics$Side" + WhichSide + "$Profile$DataAll$Stat_Grp"
//							+ "*FUNCTION*Grid*num_row SET " + "3" + "\0");
					
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$5$Txt01"
							+ "*GEOM*TEXT SET " + "TACKLES"+ "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$6$Txt01"
							+ "*GEOM*TEXT SET " + "TACKLES POINTS" + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$7$Txt01"
							+ "*GEOM*TEXT SET " + "TACKLES SR" + "\0");
					
					for(PlayerStats plyrStat : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
						if(plyrStat.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$5$Txt02"
									+ "*GEOM*TEXT SET " + plyrStat.getTackles().get(0).getTotalTackles() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$6$Txt02"
									+ "*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
							
							if(plyrStat.getTackles().get(0).getTotalTackles() > 0) {
								double sr_val = (((double)plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() / 
										(double)plyrStat.getTackles().get(0).getTotalTackles()) * 100);
								
								if(sr_val > 0) {
									print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$7$Txt02"
											+ "*GEOM*TEXT SET " + (int)sr_val + "\0");
								}else {
									print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$7$Txt02"
											+ "*GEOM*TEXT SET " + "-" + "\0");
								}
							}else {
								print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$7$Txt02"
										+ "*GEOM*TEXT SET " + "-" + "\0");
							}
						}
					}
					for(PlayerStats plyrStat : match.getApi_Match().getAwayTeamStats().getPlayerStats()) {
						if(plyrStat.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$5$Txt02"
									+ "*GEOM*TEXT SET " + plyrStat.getTackles().get(0).getTotalTackles() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$6$Txt02"
									+ "*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
							
							if(plyrStat.getTackles().get(0).getTotalTackles() > 0) {
								double sr_val = (((double)plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() / 
										(double)plyrStat.getTackles().get(0).getTotalTackles()) * 100);
								
								if(sr_val > 0) {
									print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$7$Txt02"
											+ "*GEOM*TEXT SET " + (int)sr_val + "\0");
								}else {
									print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$7$Txt02"
											+ "*GEOM*TEXT SET " + "-" + "\0");
								}
							}else {
								print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$7$Txt02"
										+ "*GEOM*TEXT SET " + "-" + "\0");
							}
						}
					}
					break;
				case "ALL-ROUNDER":
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$3$Txt01"
							+ "*GEOM*TEXT SET ALL ROUNDER\0");
					
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$4"
							+ "*ACTIVE SET 1\0");
//					print_writer.println("-1 RENDERER*TREE*$gfx_Side_Full_Frame$AllGraphics$Side" + WhichSide + "$Profile$DataAll$Stat_Grp"
//							+ "*FUNCTION*Grid*num_row SET " + "4" + "\0");
					
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$4$Txt02"
							+ "*GEOM*TEXT SET " + "RAIDS"+ "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$5$Txt02"
							+ "*GEOM*TEXT SET " + "RAID POINTS"+ "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$6$Txt01"
							+ "*GEOM*TEXT SET " + "TACKLES" + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$7$Txt01"
							+ "*GEOM*TEXT SET " + "TACKLE POINTS" + "\0");
					
					for(PlayerStats plyrStat : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
						if(plyrStat.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$4$Txt02"
									+ "*GEOM*TEXT SET " + plyrStat.getRaids().get(0).getTotalRaids() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$5$Txt02"
									+ "*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
							
							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$6$Txt02"
									+ "*GEOM*TEXT SET " + plyrStat.getTackles().get(0).getTotalTackles() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$7$Txt02"
									+ "*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
						}
					}
					
					for(PlayerStats plyrStat : match.getApi_Match().getAwayTeamStats().getPlayerStats()) {
						if(plyrStat.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$4$Txt02"
									+ "*GEOM*TEXT SET " + plyrStat.getRaids().get(0).getTotalRaids() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$5$Txt02"
									+ "*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
							
							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$6$Txt02"
									+ "*GEOM*TEXT SET " + plyrStat.getTackles().get(0).getTotalTackles() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$7$Txt02"
									+ "*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
						}
					}
					break;
				}
				
				break;
			case "TOURNAMENT":
				print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side0" + WhichSide + "$Txt"
						+ "*GEOM*TEXT SET " + "THIS SERIES" + "\0");
				
				//List<PlayerPreMatchData> playerPreMatchDataList =  KabaddiFunctions.getPlayerPreMatchData(match, kabaddiservice);
				List<PlayerPreMatchData> pastAndCurrData = KabaddiFunctions.getPastAndCurrentMatchData(playerPreMatchData, match, kabaddiservice);
				print_writer.println("-1 RENDERER*TREE*$gfx_Side_Full_Frame$SubHeader$Side" + WhichSide + "$txt_SubHead*GEOM*TEXT SET " + 
						match.getTournament() + "\0");
				switch(RoleType.toUpperCase()) {
				case "RAIDER":
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$3$Txt01"
							+ "*GEOM*TEXT SET RAIDER\0");
					
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$4"
							+ "*ACTIVE SET 1\0");
					
//					print_writer.println("-1 RENDERER*TREE*$gfx_Side_Full_Frame$AllGraphics$Side" + WhichSide + "$Profile$DataAll$Stat_Grp"
//							+ "*FUNCTION*Grid*num_row SET " + "4" + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$4$Txt01"
							+ "*GEOM*TEXT SET " + "MATCHES" + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$5$Txt01"
							+ "*GEOM*TEXT SET " + "RAID POINTS" + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$6$Txt01"
							+ "*GEOM*TEXT SET " + "AVG RAID POINTS" + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$7$Txt01"
							+ "*GEOM*TEXT SET " + "SUPER 10s" + "\0");
					for(PlayerPreMatchData pmdata : pastAndCurrData) {
						if(pmdata.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$4$Txt02"
									+ "*GEOM*TEXT SET " + pmdata.getMatches() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$5$Txt02"
									+ "*GEOM*TEXT SET " + pmdata.getTotalRaidPoints() + "\0");
							
							if(pmdata.getMatches()>0) {
								print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$6$Txt02"
										+ "*GEOM*TEXT SET " + pmdata.getTotalRaidPoints()/pmdata.getMatches() + "\0");
							}else {
								print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$6$Txt02"
										+ "*GEOM*TEXT SET " + "-" + "\0");
							}
							if(pmdata.getSuperTen() > 0) {
								print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$7$Txt02"
										+ "*GEOM*TEXT SET " + pmdata.getSuperTen() + "\0");
							}else {
								print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$7$Txt02"
										+ "*GEOM*TEXT SET " + "-" + "\0");
							}
						}
					}
					break;
				case "DEFENDER":
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$3$Txt01"
							+ "*GEOM*TEXT SET DEFENDER\0");
					
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$4"
							+ "*ACTIVE SET 1\0");
					
//					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$Profile$DataAll$Stat_Grp"
//							+ "*FUNCTION*Grid*num_row SET " + "4" + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$4$Txt01"
							+ "*GEOM*TEXT SET " + "MATCHES"+ "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$5$Txt01"
							+ "*GEOM*TEXT SET " + "TACKLE POINTS" + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$6$Txt01"
							+ "*GEOM*TEXT SET " + "AVG TACKLE POINTS" + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$7$Txt01"
							+ "*GEOM*TEXT SET " + "HIGH-5s" + "\0");
					
					for(PlayerPreMatchData pmdata : pastAndCurrData) {
						if(pmdata.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							
							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$4$Txt02"
									+ "*GEOM*TEXT SET " + pmdata.getMatches() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$5$Txt02"
									+ "*GEOM*TEXT SET " + pmdata.getTotalTacklePoints() + "\0");
							if(pmdata.getMatches() > 0) {
								print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$6$Txt02"
										+ "*GEOM*TEXT SET " + pmdata.getTotalTacklePoints()/pmdata.getMatches() + "\0");
							}else {
								print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$6$Txt02"
										+ "*GEOM*TEXT SET " + "-" + "\0");
							}
							if(pmdata.getHighFive() > 0) {
								print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$7$Txt02"
										+ "*GEOM*TEXT SET " + pmdata.getHighFive() + "\0");
							}else {
								print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$7$Txt02"
										+ "*GEOM*TEXT SET " + "-" + "\0");
							}
						}
					}
					break;
				case "ALL-ROUNDER":
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$3$Txt01"
							+ "*GEOM*TEXT SET ALL ROUNDER\0");
					
//					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$Profile$DataAll$Stat_Grp"
//							+ "*FUNCTION*Grid*num_row SET " + "3" + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$4"
							+ "*ACTIVE SET 0\0");
					
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$5$Txt01"
							+ "*GEOM*TEXT SET " + "MATCHES"+ "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$6$Txt01"
							+ "*GEOM*TEXT SET " + "RAID POINTS" + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$7$Txt01"
							+ "*GEOM*TEXT SET " + "TACKLE POINTS" + "\0");
					
					for(PlayerPreMatchData pmdata : pastAndCurrData) {
						if(pmdata.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							
							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$5$Txt02"
									+ "*GEOM*TEXT SET " + pmdata.getMatches() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$6$Txt02"
									+ "*GEOM*TEXT SET " + pmdata.getTotalRaidPoints() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$PlayerProfile$7$Txt02"
									+ "Dehighlight$txt_Value*GEOM*TEXT SET " + pmdata.getTotalTacklePoints() + "\0");
						}
					}
					
					break;
				}
				break;
			}
		}
	}
	public void populateFFTeamLineUp(PrintWriter print_writer,String viz_scene, Match match, Configurations config, int WhichSide, 
			KabaddiService kabaddiservice) throws InterruptedException, IOException, SAXException, ParserConfigurationException, FactoryConfigurationError
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			int row_id=1;
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$Select*FUNCTION*Omo*vis_con SET " + "9" + "\0");
			print_writer.println("-1 RENDERER*TREE*$gfx_Full_Frame$Main$Sponsor$Side1$Select_Sponsor*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side0" + WhichSide + "$Header$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side0" + WhichSide + "$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Left$Logo_Grp$Side0" + WhichSide + "$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Right$Logo_Grp$Side0" + WhichSide + "$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side0" + WhichSide + "$Header$Type02$HomeTeamNameAll$Txt01"
							+ "*GEOM*TEXT SET " + LineUp_Team.getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side0" + WhichSide + "$Header$Type02$HomeTeamNameAll$Txt02"
							+ "*GEOM*TEXT SET " + LineUp_Team.getTeamName3() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type02$Logo*TEXTURE*IMAGE SET "+ logo_path + 
					LineUp_Team.getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side0" + WhichSide + "$Info_Grp$Txt"
					+ "*GEOM*TEXT SET \0");
			if(kabaddiservice.getStaffs().size() > 0) {
				for(Staff st : kabaddiservice.getStaffs()) {
					if(st.getClubId() == LineUp_Team.getTeamId()) {
						print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side0" + WhichSide + "$Info_Grp$Txt"
								+ "*GEOM*TEXT SET " + st.getRole() + ": " + st.getName() + "\0");
					}
				}
			}
			
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Left$Logo_Grp$Side0" + WhichSide + "$Logo"
							+ "*TEXTURE*IMAGE SET "+ logo_path + LineUp_Team.getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Right$Logo_Grp$Side0" + WhichSide + "$Logo"
							+ "*TEXTURE*IMAGE SET "+ logo_path + LineUp_Team.getTeamBadge() + "\0");
					
			print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side0" + WhichSide + "$Txt"
					+ "*GEOM*TEXT SET " + "STARTING 7" + "\0");
			
//			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$Formation$DataAll$HomeTeam$1" + 
//					"$Header$Txt01*GEOM*TEXT SET \0");
			
			for(Player player : Playing_Seven) {
				 
				row_id = row_id + 1;
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$Formation$DataAll$" + row_id + 
						"$Image_GRP$Txt01*GEOM*TEXT SET " + player.getJersey_number() + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$Formation$DataAll$" + row_id + 
						"$Name_GRP$Name*GEOM*TEXT SET " + player.getFull_name() + "\0");
				
				if(player.getCaptain().equalsIgnoreCase(KabaddiUtil.CAPTAIN)) {
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$Formation$DataAll$" + row_id + 
							"$Name_GRP$Txt03*ACTIVE SET 1\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$Formation$DataAll$" + row_id + 
							"$Name_GRP$Txt03*GEOM*TEXT SET (C)\0");
				}else{
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$Formation$DataAll$" + row_id + 
							"$Name_GRP$Txt03*ACTIVE SET 1\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$Formation$DataAll$" + row_id + 
							"$Name_GRP$Txt03*GEOM*TEXT SET \0");
				}
				
//				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$Formation$DataAll$AwayTeam$" + (row_id+1) + 
//						"$Txt01*GEOM*TEXT SET " + player.getJersey_number() + "\0");
				
				if(player.getRole() != null) {
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$Formation$DataAll$" + row_id + 
							"$Name_GRP$Txt02*GEOM*TEXT SET " + player.getRole().toUpperCase() + "\0");
					
				}else {
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$Formation$DataAll$" + row_id + 
							"$Name_GRP$Txt02*GEOM*TEXT SET \0");
				}
				
				if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$Formation$DataAll$" + (row_id) + 
							"$Image_GRP$img*TEXTURE*IMAGE SET " + photo_path + LineUp_Team.getTeamBadge() + "\\\\" + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				} else {
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + WhichSide + "$Formation$DataAll$" + (row_id) + 
							"$Image_GRP$img*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + local_photo_path + LineUp_Team.getTeamBadge() + "\\\\" + 
							player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				}
			}
		}
	}
	
	public void populateFFTeamAndSubstitutes(PrintWriter print_writer,String viz_scene, Match match, Configurations config, int WhichSide, KabaddiService kabaddiservice) {
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Select*FUNCTION*Omo*vis_con SET " + "3" + "\0");
				print_writer.println("-1 RENDERER*TREE*$gfx_Full_Frame$Main$Sponsor$Side1$Select_Sponsor*FUNCTION*Omo*vis_con SET " + "0" + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Select*FUNCTION*Omo*vis_con SET " + "0" + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side01$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$BG$Left$Logo_Grp$Side01$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$BG$Right$Logo_Grp$Side01$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type01$HomeTeamNameAll$Txt01"
								+ "*GEOM*TEXT SET " + match.getHomeTeam().getTeamName2() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type01$HomeTeamNameAll$Txt02"
								+ "*GEOM*TEXT SET " + match.getHomeTeam().getTeamName3() + "\0");
						
			    print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type01$AwayTeamNameAll$Txt01"
								+ "*GEOM*TEXT SET " + match.getAwayTeam().getTeamName2() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type01$AwayTeamNameAll$Txt02"
								+ "*GEOM*TEXT SET " + match.getAwayTeam().getTeamName3() + "\0");
						
				print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Info_Grp$Txt"
								+ "*GEOM*TEXT SET " + match.getMatchIdent() + "\0");
						
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Playing7$BaseGrp$HomeTeam"
						+ "*ACTIVE SET 1\0");
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Playing7$BaseGrp$AwayTeam"
						+ "*ACTIVE SET 1\0");
		
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Playing7$BaseGrp$HomeTeam$Logo"
								+ "*TEXTURE*IMAGE SET "+ logo_path + match.getHomeTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Playing7$BaseGrp$AwayTeam$Logo"
								+ "*TEXTURE*IMAGE SET "+ logo_path + match.getAwayTeam().getTeamBadge() + "\0");
						
				print_writer.println("-1 RENDERER*TREE*$Main$BG$Left$Logo_Grp$Side01$Logo"
								+ "*TEXTURE*IMAGE SET "+ logo_path + match.getHomeTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$BG$Right$Logo_Grp$Side01$Logo"
								+ "*TEXTURE*IMAGE SET "+ logo_path + match.getAwayTeam().getTeamBadge() + "\0");
						
				print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side01$Txt"
								+ "*GEOM*TEXT SET " + "SQUAD" + "\0");
		}
	}
	
	public void populateFFSubstitutes(PrintWriter print_writer,String viz_scene, Match match, Configurations config, int WhichSide, KabaddiService kabaddiservice) {
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			
			int totSize = 0;
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Select*FUNCTION*Omo*vis_con SET " + "10" + "\0");
				print_writer.println("-1 RENDERER*TREE*$gfx_Full_Frame$Main$Sponsor$Side1$Select_Sponsor*FUNCTION*Omo*vis_con SET " + "0" + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Select*FUNCTION*Omo*vis_con SET " + "0" + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side01$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$BG$Left$Logo_Grp$Side01$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$BG$Right$Logo_Grp$Side01$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type01$HomeTeamNameAll$Txt01"
								+ "*GEOM*TEXT SET " + match.getHomeTeam().getTeamName2() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type01$HomeTeamNameAll$Txt02"
								+ "*GEOM*TEXT SET " + match.getHomeTeam().getTeamName3() + "\0");
						
			    print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type01$AwayTeamNameAll$Txt01"
								+ "*GEOM*TEXT SET " + match.getAwayTeam().getTeamName2() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type01$AwayTeamNameAll$Txt02"
								+ "*GEOM*TEXT SET " + match.getAwayTeam().getTeamName3() + "\0");
						
				print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Info_Grp$Txt"
								+ "*GEOM*TEXT SET " + match.getMatchIdent() + "\0");
						
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$BaseGrp$HomeTeam"
						+ "*ACTIVE SET 1\0");
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$BaseGrp$AwayTeam"
						+ "*ACTIVE SET 1\0");
		
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$BaseGrp$HomeTeam$Logo"
								+ "*TEXTURE*IMAGE SET "+ logo_path + match.getHomeTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$BaseGrp$AwayTeam$Logo"
								+ "*TEXTURE*IMAGE SET "+ logo_path + match.getAwayTeam().getTeamBadge() + "\0");
						
				print_writer.println("-1 RENDERER*TREE*$Main$BG$Left$Logo_Grp$Side01$Logo"
								+ "*TEXTURE*IMAGE SET "+ logo_path + match.getHomeTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$BG$Right$Logo_Grp$Side01$Logo"
								+ "*TEXTURE*IMAGE SET "+ logo_path + match.getAwayTeam().getTeamBadge() + "\0");
						
				print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side01$Txt"
								+ "*GEOM*TEXT SET " + "SUBSTITUTES" + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$HomeTeam$1" 
						+ "$Header$Txt01*GEOM*TEXT SET \0");
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$AwayTeam$1" 
						+ "$Header$Txt01*GEOM*TEXT SET \0");
				
				if(match.getHomeSubstitutes().size() == 7) {
					
					totSize = 7;
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$HomeTeam$Select" 
							+ "*FUNCTION*Omo*vis_con SET 0\0");
				}else if(match.getHomeSubstitutes().size() == 8) {
					totSize = 8;
					
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$HomeTeam$Select" 
							+ "*FUNCTION*Omo*vis_con SET 1\0");
				}
				
				for(int j=1;j<=8;j++) {
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$AwayTeam$" + j 
							+ "*ACTIVE SET 0\0");
					
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$HomeTeam$" + totSize + "$" + j 
							+ "*ACTIVE SET 0\0");
				}
				
				for(int i=0;i<=match.getHomeSubstitutes().size()-1;i++) {
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$HomeTeam$" + totSize + "$" + (i+1) 
							+ "*ACTIVE SET 1\0");
					
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$HomeTeam$" + totSize + "$" + (i+1) 
							+ "$Txt01*GEOM*TEXT SET " + match.getHomeSubstitutes().get(i).getJersey_number() + "\0");
					
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$HomeTeam$" + totSize + "$" + (i+1) 
							+ "$Name*GEOM*TEXT SET " + match.getHomeSubstitutes().get(i).getFull_name() + "\0");
					
					if(match.getHomeSubstitutes().get(i).getRole() != null) {
						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$HomeTeam$" + totSize + "$" + (i+1) 
								+ "$Txt02*GEOM*TEXT SET " + match.getHomeSubstitutes().get(i).getRole().toUpperCase() + "\0");
					}else {
						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$HomeTeam$" + totSize + "$" + (i+1) 
								+ "$Txt02*GEOM*TEXT SET " + "" + "\0");
					}

					if(match.getHomeSubstitutes().get(i).getCaptain().equalsIgnoreCase(KabaddiUtil.CAPTAIN)) {
						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$HomeTeam$" + totSize + "$" + (i+1) 
								+ "$Txt03*GEOM*TEXT SET " + "(C)" + "\0");
					}else {
						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$HomeTeam$" + totSize + "$" + (i+1) 
								+ "$Txt03*GEOM*TEXT SET " + "" + "\0");
					}
					
				}
				
				for(int i=0;i<=match.getAwaySubstitutes().size()-1;i++) {
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$AwayTeam$" + (i+1) 
							+ "*ACTIVE SET 1\0");
					
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$AwayTeam$" + (i+1) 
							+ "$Txt01*GEOM*TEXT SET " + match.getAwaySubstitutes().get(i).getJersey_number() + "\0");
					
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$AwayTeam$" + (i+1) 
							+ "$Name*GEOM*TEXT SET " + match.getAwaySubstitutes().get(i).getFull_name() + "\0");
					if(match.getAwaySubstitutes().get(i).getRole() != null) {
						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$AwayTeam$" + (i+1) 
								+ "$Txt02*GEOM*TEXT SET " + match.getAwaySubstitutes().get(i).getRole().toUpperCase() + "\0");
					}else {
						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$AwayTeam$" + (i+1) 
								+ "$Txt02*GEOM*TEXT SET " + "" + "\0");
					}
					
					if(match.getAwaySubstitutes().get(i).getCaptain().equalsIgnoreCase(KabaddiUtil.CAPTAIN)) {
						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$AwayTeam$" + (i+1) 
								+ "$Txt03*GEOM*TEXT SET " + "(C)" + "\0");
					}else {
						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$AwayTeam$" + (i+1) 
								+ "$Txt03*GEOM*TEXT SET " + "" + "\0");
				}
			}
		}
	}
	
	public void populateFFSquad(PrintWriter print_writer,String viz_scene, int teamId , Match match, Configurations config, int WhichSide, 
			KabaddiService kabaddiservice) {
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Select*FUNCTION*Omo*vis_con SET " + "10" + "\0");
			print_writer.println("-1 RENDERER*TREE*$gfx_Full_Frame$Main$Sponsor$Side1$Select_Sponsor*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side01$Select*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Left$Logo_Grp$Side01$Select*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BG$Right$Logo_Grp$Side01$Select*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type02$HomeTeamNameAll$Txt01"
							+ "*GEOM*TEXT SET " + LineUp_Team.getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type02$HomeTeamNameAll$Txt02"
							+ "*GEOM*TEXT SET " + LineUp_Team.getTeamName3() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Header$Type02$Logo*TEXTURE*IMAGE SET "+ logo_path + 
					LineUp_Team.getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Info_Grp$Txt"
					+ "*GEOM*TEXT SET \0");
			if(kabaddiservice.getStaffs().size() > 0) {
				for(Staff st : kabaddiservice.getStaffs()) {
					if(st.getClubId() == LineUp_Team.getTeamId()) {
						print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side01$Info_Grp$Txt"
								+ "*GEOM*TEXT SET " + st.getRole() + " - " + st.getName() + "\0");
					}
				}
			}
			
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$BaseGrp$HomeTeam"
							+ "*ACTIVE SET 0\0");
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$BaseGrp$AwayTeam"
							+ "*ACTIVE SET 0\0");
				
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$HomeTeam$1" 
					+ "$Header$Txt01*GEOM*TEXT SET STARTING 7\0");
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$AwayTeam$1" 
					+ "$Header$Txt01*GEOM*TEXT SET SUBSTITUTES\0");
					
			print_writer.println("-1 RENDERER*TREE*$Main$Sub_Header_GRP$Side01$Txt"
							+ "*GEOM*TEXT SET " + match.getMatchIdent() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$HomeTeam$Select" 
					+ "*FUNCTION*Omo*vis_con SET 0\0");
			
			for(int j=1;j<=8;j++) {
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$AwayTeam$" + j 
						+ "*ACTIVE SET 0\0");
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$HomeTeam$7$" + j 
						+ "*ACTIVE SET 0\0");
			}
			
			for(int i=0;i<=Playing_Seven.size()-1;i++) {
				
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$HomeTeam$7$" + (i+1) 
						+ "*ACTIVE SET 1\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$HomeTeam$7$" + (i+1) 
						+ "$Txt01*GEOM*TEXT SET " + Playing_Seven.get(i).getJersey_number() + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$HomeTeam$7$" + (i+1) 
						+ "$Name*GEOM*TEXT SET " + Playing_Seven.get(i).getFull_name() + "\0");
				
				if(Playing_Seven.get(i).getRole() != null) {
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$HomeTeam$7$" + (i+1) 
							+ "$Txt02*GEOM*TEXT SET " + Playing_Seven.get(i).getRole().toUpperCase() + "\0");
				}else {
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$HomeTeam$7$" + (i+1) 
							+ "$Txt02*GEOM*TEXT SET " + "" + "\0");
				}

				if(Playing_Seven.get(i).getCaptain().equalsIgnoreCase(KabaddiUtil.CAPTAIN)) {
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$HomeTeam$7$" + (i+1) 
							+ "$Txt03*GEOM*TEXT SET " + "(C)" + "\0");
				}else {
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$HomeTeam$7$" + (i+1) 
							+ "$Txt03*GEOM*TEXT SET " + "" + "\0");
				}
				
			}
			
			for(int i=0;i<=otherSquad.size()-1;i++) {
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$AwayTeam$" + (i+1)
						+ "*ACTIVE SET 1\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$AwayTeam$" + (i+1) 
						+ "$Txt01*GEOM*TEXT SET " + otherSquad.get(i).getJersey_number() + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$AwayTeam$" + (i+1) 
						+ "$Name*GEOM*TEXT SET " + otherSquad.get(i).getFull_name() + "\0");
				if(otherSquad.get(i).getRole() != null) {
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$AwayTeam$" + (i+1) 
							+ "$Txt02*GEOM*TEXT SET " + otherSquad.get(i).getRole().toUpperCase() + "\0");
				}else {
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$AwayTeam$" + (i+1) 
							+ "$Txt02*GEOM*TEXT SET " + "" + "\0");
				}
				
				if(otherSquad.get(i).getCaptain().equalsIgnoreCase(KabaddiUtil.CAPTAIN)) {
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$AwayTeam$" + (i+1) 
							+ "$Txt03*GEOM*TEXT SET " + "(C)" + "\0");
				}else {
					print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Squad_Individual$DataAll$AwayTeam$" + (i+1) 
							+ "$Txt03*GEOM*TEXT SET " + "" + "\0");
			}
		}
	}
}
	private void populateLT(String ValueToProcess, PrintWriter print_writer, Configurations config,int whichSide) throws InterruptedException {
        Map<String, Object> rowData =  KabaddiFunctions.ReadExcel(KabaddiUtil.LT_EXCEL).get(ValueToProcess);
        
		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$Cards$Select_Cards*FUNCTION*Omo*vis_con SET " + "0" + "\0");

        print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Stat*ACTIVE SET 0\0");
        print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$2$Title*ACTIVE SET 0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$3$Title*ACTIVE SET 0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$4$Title*ACTIVE SET 0\0");
		
        if ((rowData.get("IS PHOTO?") != null ? rowData.get("IS PHOTO?").toString().trim() : "").toString().equalsIgnoreCase("Y")) {
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 1\0");
			if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
						excel_photo_path + "\\\\" + (rowData.get("PHOTO") != null ? rowData.get("PHOTO").toString().trim() : "") + KabaddiUtil.PNG_EXTENSION + " \0");
			} else {
				if (!new File("\\\\" + config.getIpAddress() + "\\c\\Images\\UPKL\\KPI\\"
						+ (rowData.get("PHOTO") != null ? rowData.get("PHOTO").toString().trim() : "") + KabaddiUtil.PNG_EXTENSION).exists()) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 0\0");
				}
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
						config.getIpAddress() + "\\\\" + local_excel_photo_path+ (rowData.get("PHOTO") != null ? rowData.get("PHOTO").toString().trim() : "") + KabaddiUtil.PNG_EXTENSION + " \0");
			}
        } else {
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 0\0");
        }
        
		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Badge$Side" + whichSide + "$img_Badge*TEXTURE*IMAGE SET " + 
				logo_path + (rowData.get("LOGO") != null ? rowData.get("LOGO").toString().trim() : "") + "\0");
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_FirstName*GEOM*TEXT SET " + 
				(rowData.get("FIRSTNAME") != null ? rowData.get("FIRSTNAME").toString().trim() : "") + "\0");
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET " + 
				(rowData.get("SURNAME") != null ? rowData.get("SURNAME").toString().trim() : "") + "\0");
		
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
				(rowData.get("HEADER2") != null ? rowData.get("HEADER2").toString().trim() : "") + "\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " + 
				(rowData.get("SUB HEADER") != null ? rowData.get("SUB HEADER").toString().trim() : "") + "\0");
		
        int cols = rowData.get("COLS") != null ? (rowData.get("COLS") instanceof Number ? ((Number) rowData.get("COLS")).intValue() : Integer.parseInt(rowData.get("COLS").toString().trim())) : 0;
        int rows = rowData.get("ROWS") != null ? (rowData.get("ROWS") instanceof Number ? ((Number) rowData.get("ROWS")).intValue() : Integer.parseInt(rowData.get("ROWS").toString().trim())) : 0;

        // Header of table and All Row
        
        if(rows == 1) {
        	print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Title*ACTIVE SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$2$Title*ACTIVE SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$3$Title*ACTIVE SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$4$Title*ACTIVE SET 0\0");
			
			for (int j = 1; j <= cols; j++) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Stats$" + j + 
						"$Dehighlight$txt_Title*GEOM*TEXT SET " + (rowData.get("H" + j) != null ? rowData.get("H" + j).toString().trim() : "") + " \0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Stats$" + j + 
						"$Dehighlight$txt_Value*GEOM*TEXT SET " + (rowData.get("R1" + "." + j) != null ? rowData.get("R1" + "." + j).toString().trim() : "") + " \0");
            }
        }else {
        	for (int j = 1; j <= cols; j++) {
            	print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Title$Dehighlight$txt_" 
            			+ j + "*GEOM*TEXT SET " + (rowData.get("H" + j) != null ? rowData.get("H" + j).toString().trim() : "") + " \0");
            	
            	print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$2$Stat$Dehighlight$fig_" 
            			+ j + "*GEOM*TEXT SET " + (rowData.get("R1" + "." + j) != null ? rowData.get("R1" + "." + j).toString().trim() : "") + " \0");
            	print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$3$Stat$Dehighlight$fig_" 
            			+ j + "*GEOM*TEXT SET " + (rowData.get("R2" + "." + j) != null ? rowData.get("R2" + "." + j).toString().trim() : "") + " \0");
            	print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$4$Stat$Dehighlight$fig_" 
            			+ j + "*GEOM*TEXT SET " + (rowData.get("R3" + "." + j) != null ? rowData.get("R3" + "." + j).toString().trim() : "") + " \0");
            }
        }
	}
	
	private void populateLastFiveRaids(PrintWriter print_writer, Integer playerApiId,String Photo, List<Player> players, Match match, 
			String session_selected_broadcaster, KabaddiService kabaddiService, Configurations config,
		int whichSide) {
		if (match == null) {
			this.status = "ERROR: Match is null";
		} else {
			
			Player Player = players.stream().filter(py->py.getPlayerAPIId().equals(Integer.toString(playerApiId))).findAny().orElse(null);
			Team team = kabaddiService.getTeams().stream().filter(tm -> tm.getTeamId() == Player.getTeamId()).findAny().orElse(null);
			
			List<PlayByRaids> Raids = new ArrayList<PlayByRaids>();
			//Raids = KabaddiFunctions.LastFiveRaids(playerApiId, match.getApi_Match().getPlay_by_play().getPlayByRaids());
			Raids = KabaddiFunctions.LastFiveRaids(playerApiId, match.getApi_Match().getPlayByRaids());
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Last_5_raids$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 1\0");

			switch (Photo.toUpperCase()) {
			case "WITH_PHOTO":
				if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Last_5_raids$TopLine$ImageGrp$Side" + whichSide + "$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
							photo_path + team.getTeamBadge() + "\\\\" + Player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				} else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Last_5_raids$TopLine$ImageGrp$Side" + whichSide + "$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
							"\\\\" + config.getIpAddress() + "\\\\" + local_photo_path+ team.getTeamBadge().toUpperCase() + "\\\\"+ Player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				}
				break;
			case "WITHOUT_PHOTO":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Last_5_raids$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 0\0");
				break;
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Last_5_raids$TopLine$Badge$Side" + whichSide + "$img_Badge*TEXTURE*IMAGE SET " + 
					logo_path + team.getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Last_5_raids$TopLine$Header$Side" + whichSide + "$txt_FirstName*GEOM*TEXT SET " + 
					Player.getFirstname() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Last_5_raids$TopLine$Header$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET " + 
					(Player.getSurname() != null && !Player.getSurname().isEmpty() ? Player.getSurname() : "") + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Last_5_raids$TopLine$Header$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + "" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Last_5_raids$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " + 
					"LAST FIVE RAIDS" + "\0");
			int points =0;
			
			if(Raids!=null) {
				if(Raids.size()<5) {
					for(int i=1;i<= Raids.size();i++) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Last_5_raids$Subline$Data$Side" + whichSide +"$Points$"+i+"*ACTIVE SET 1\0");
						// success
						if(Raids.get(i-1).getRaid_outcome_id()==1) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Last_5_raids$Subline$Data$Side" + whichSide + "$Points$" + i + 
									"$Select_ScoreType*FUNCTION*Omo*vis_con SET 2\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Last_5_raids$Subline$Data$Side" + whichSide + "$Points$" + i + 
									"$fig_2*GEOM*TEXT SET "+Raids.get(i-1).getTeam().get(0).getPoints().getRaid_points().get(0).getTotalRaidPoints()+" \0");
						}// Empty Raid
						else if(Raids.get(i-1).getRaid_outcome_id()==2) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Last_5_raids$Subline$Data$Side" + whichSide + "$Points$" + i + 
									"$Select_ScoreType*FUNCTION*Omo*vis_con SET 1\0");
						}// UnSuccess
						else if(Raids.get(i-1).getRaid_outcome_id()==3) {
							if(Raids.get(i-1).getTeam().get(0).getPoints().getRaid_points().get(0).getTotalRaidPoints()>0) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Last_5_raids$Subline$Data$Side" + whichSide + "$Points$" + i + 
										"$fig_1*GEOM*TEXT SET "+Raids.get(i-1).getTeam().get(0).getPoints().getRaid_points().get(0).getTotalRaidPoints()+" \0");
							}else {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Last_5_raids$Subline$Data$Side" + whichSide + "$Points$" + i + 
										"$fig_1*GEOM*TEXT SET  X \0");
							}
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Last_5_raids$Subline$Data$Side" + whichSide + "$Points$" + i + 
									"$Select_ScoreType*FUNCTION*Omo*vis_con SET 0\0");
						}
						points += Raids.get(i-1).getTeam().get(0).getTotal_points();
					}
					for(int i=Raids.size()+1;i<=5;i++) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Last_5_raids$Subline$Data$Side" + whichSide +"$Points$"+i+"*ACTIVE SET 0\0");
					}
				}else {
					for(int i=1;i<=5;i++) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Last_5_raids$Subline$Data$Side" + whichSide +"$Points$"+i+"*ACTIVE SET 1\0");
						// success
						if(Raids.get(i-1).getRaid_outcome_id()==1) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Last_5_raids$Subline" + "$Data$Side" + whichSide + "$Points$" + i + 
									"$Select_ScoreType*FUNCTION*Omo*vis_con SET 2\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Last_5_raids$Subline" + "$Data$Side" + whichSide + "$Points$" + i + 
									"$fig_2*GEOM*TEXT SET " + Raids.get(i-1).getTeam().get(0).getPoints().getRaid_points().get(0).getTotalRaidPoints() + "\0");
							
						}// Empty Raid
						else if(Raids.get(i-1).getRaid_outcome_id()==2) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Last_5_raids$Subline$Data$Side"+whichSide +"$Points$"+i+"$Select_ScoreType"
									+ "*FUNCTION*Omo*vis_con SET 1\0");
						}// UnSuccess
						else if(Raids.get(i-1).getRaid_outcome_id()==3) {
							if(Raids.get(i-1).getTeam().get(0).getPoints().getRaid_points().get(0).getTotalRaidPoints()>0) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Last_5_raids$Subline"  + "$Data$Side" + whichSide + "$Points$" + i + 
										"$fig_1*GEOM*TEXT SET "+Raids.get(i-1).getTeam().get(0).getPoints().getRaid_points().get(0).getTotalRaidPoints()+" \0");
							}else {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Last_5_raids$Subline$Data$Side" + whichSide +"$Points$"+i+"$fig_1*GEOM*TEXT SET X \0");
							}
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Last_5_raids$Subline$Data$Side"+whichSide +"$Points$"+i+"$Select_ScoreType*FUNCTION*Omo*vis_con SET 0\0");
						}
						points += Raids.get(i-1).getTeam().get(0).getPoints().getRaid_points().get(0).getTotalRaidPoints();
					}
				}
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Last_5_raids$Subline$Data$Side" +whichSide +"$Total_Ponts$txt_Value*GEOM*TEXT SET "+points+" \0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Last_5_raids$Subline$Data$Side" + whichSide +"$Total_Ponts$txt_Stat*GEOM*TEXT SET "+"PTS"+" \0");
			}else {
				this.status = "ERROR: Player Raids data is not found";
			}
		}
	}
	public void populateStaff(PrintWriter print_writer,String cardType, Staff st,List<Team> team ,Match match, 
			String selectedbroadcaster,KabaddiService kabaddiService,int whichSide,Configurations config) throws InterruptedException, IOException{
		if (match == null) {
			this.status = "ERROR: Match is null";
		} else {
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$Cards$Select_Cards*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Badge$Side" + whichSide + "$img_Badge*TEXTURE*IMAGE SET " + 
					logo_path + team.get(st.getClubId() - 1).getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_FirstName*GEOM*TEXT SET " + st.getName() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*ACTIVE SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET " + "" + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + "" + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " + 
					st.getRole().toUpperCase() + " - " + team.get(st.getClubId() - 1).getTeamName1().toUpperCase() + "\0");
			
			switch(cardType.toUpperCase()){
			case "NONE":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$Cards$Select_Cards*FUNCTION*Omo*vis_con SET 0 \0");
				break;
			case "YELLOW":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$Cards$Select_Cards*FUNCTION*Omo*vis_con SET 2 \0");
				break;
			case "RED":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$Cards$Select_Cards*FUNCTION*Omo*vis_con SET 3 \0");
				break;
			case "GREEN":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$Cards$Select_Cards*FUNCTION*Omo*vis_con SET 1 \0");
				break;
			}
		}
	}
	
	public void populateSub(PrintWriter print_writer, int OutPlayer, int InPlayer, 
			Match match, String selectedbroadcaster,KabaddiService kabaddiservice,int whichSide,Configurations config) throws InterruptedException, IOException
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		} else {
			
			Player player = kabaddiservice.getAllPlayer().stream().filter(plyrs -> plyrs.getPlayerId() == InPlayer).findAny().orElse(null);
			Player plyr = kabaddiservice.getAllPlayer().stream().filter(plyrs -> plyrs.getPlayerId() == OutPlayer).findAny().orElse(null);
			Team team = kabaddiservice.getTeams().stream().filter(tms -> tms.getTeamId() == player.getTeamId()).findAny().orElse(null);
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LT_Substitute$TopLine$ImageGrp$Side1$Select_Image*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LT_Substitute$TopLine$Header$Side1$Select_Arrow*FUNCTION*Omo*vis_con SET 0 \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LT_Substitute$TopLine$Info$Side1$Select_Arrow*ACTIVE SET 0 \0");

			if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LT_Substitute$TopLine$ImageGrp$Side1$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
						photo_path + team.getTeamBadge() + "\\\\" + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
			} else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LT_Substitute$TopLine$ImageGrp$Side1$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
						config.getIpAddress() + "\\\\" + local_photo_path+ team.getTeamBadge().toUpperCase() + "\\\\"+ player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
			}

			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LT_Substitute$TopLine$Badge$Side1$img_Badge*TEXTURE*IMAGE SET " + 
					logo_path + team.getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LT_Substitute$TopLine$Header$Side1$txt_FirstName*GEOM*TEXT SET " + 
					player.getFirstname() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LT_Substitute$TopLine$Header$Side1$txt_LastName*ACTIVE SET "
					+ (player.getSurname() != null && !player.getSurname().isEmpty()?"1":"0") + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LT_Substitute$TopLine$Header$Side1$txt_LastName*GEOM*TEXT SET " + 
					(player.getSurname() != null && !player.getSurname().isEmpty()?player.getSurname():"")  + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LT_Substitute$TopLine$Info$Side1$txt_PlayerName*GEOM*TEXT SET " 
					+ (player.getRole() != null ? player.getRole().toUpperCase() : "") + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LT_Substitute$Subline$Data$Side1$txt_1*GEOM*TEXT SET \0");
			
			//----------------------------------------------------- out player -------------------------------------------------//
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LT_Substitute$TopLine$ImageGrp$Side2$Select_Image*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LT_Substitute$TopLine$Header$Side2$Select_Arrow*FUNCTION*Omo*vis_con SET 1 \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LT_Substitute$TopLine$Info$Side2$Select_Arrow*ACTIVE SET 0 \0");

			if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LT_Substitute$TopLine$ImageGrp$Side2$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
						photo_path + team.getTeamBadge() + "\\\\" + plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
			} else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LT_Substitute$TopLine$ImageGrp$Side2$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
						config.getIpAddress() + "\\\\" + local_photo_path+ team.getTeamBadge().toUpperCase() + "\\\\"+ plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
			}

			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LT_Substitute$TopLine$Badge$Side2$img_Badge*TEXTURE*IMAGE SET " 
					+ logo_path + team.getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LT_Substitute$TopLine$Header$Side2$txt_FirstName*GEOM*TEXT SET " 
					+ plyr.getFirstname() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LT_Substitute$TopLine$Header$Side2$txt_LastName*ACTIVE SET "
					+ (plyr.getSurname() != null && !plyr.getSurname().isEmpty()?"1":"0") + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LT_Substitute$TopLine$Header$Side2$txt_LastName*GEOM*TEXT SET " + 
					(plyr.getSurname() != null && !plyr.getSurname().isEmpty()?plyr.getSurname():"")  + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LT_Substitute$TopLine$Info$Side2$txt_PlayerName*GEOM*TEXT SET " 
					+ (plyr.getRole() != null ? plyr.getRole().toUpperCase() : "") + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LT_Substitute$Subline$Data$Side2$txt_1*GEOM*TEXT SET \0");
		}
	}
	
	public void populateNameSuperCard(PrintWriter print_writer, int TeamId, String cardType, int playerId,String Photo, 
			Match match, String selectedbroadcaster,KabaddiService kabaddiservice,int whichSide,Configurations config) throws InterruptedException, IOException
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		} else {
			
			int l = 4;
			Player player = kabaddiservice.getAllPlayer().stream().filter(plyrs -> plyrs.getPlayerId() == playerId).findAny().orElse(null);
			Team team = kabaddiservice.getTeams().stream().filter(tms -> tms.getTeamId() == TeamId).findAny().orElse(null);
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$Cards$Select_Cards*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 1\0");

			switch (Photo.toUpperCase()) {
			case "WITH_PHOTO":
				if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
							photo_path + team.getTeamBadge() + "\\\\" + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				} else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
							"\\\\" + config.getIpAddress() + "\\\\" + local_photo_path + team.getTeamBadge().toUpperCase() + "\\\\" + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				}
				break;
			case "WITHOUT_PHOTO":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 0\0");
				break;
			}

			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Badge$Side" + whichSide + "$img_Badge*TEXTURE*IMAGE SET " + 
					logo_path + team.getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_FirstName*GEOM*TEXT SET " + 
					player.getFirstname() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*ACTIVE SET " 
					+ (player.getSurname() != null && !player.getSurname().isEmpty() ? "1" : "0") + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET " + 
					(player.getSurname() != null && !player.getSurname().isEmpty() ? player.getSurname() : "")  + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + "" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " + 
					(player.getRole() != null ? player.getRole().toUpperCase() : "") + "\0");
			
			switch(cardType.toUpperCase()){
			case "YELLOW":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$Cards$Select_Cards*FUNCTION*Omo*vis_con SET 2 \0");
				TimeUnit.MILLISECONDS.sleep(l);
				break;
			case "RED":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$Cards$Select_Cards*FUNCTION*Omo*vis_con SET 3 \0");
				TimeUnit.MILLISECONDS.sleep(l);
				break;
			case "GREEN":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$Cards$Select_Cards*FUNCTION*Omo*vis_con SET 1 \0");
				TimeUnit.MILLISECONDS.sleep(l);
				break;
			}		
		}
	}
	
	public void populateNameSuperDB(PrintWriter print_writer,String viz_scene, NameSuper ns ,Match match, String selectedbroadcaster,int whichSide) throws InterruptedException, IOException
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		} else {
			
			int l = 4;
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$Cards$Select_Cards*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Badge$Side" + whichSide + "$img_Badge*TEXTURE*IMAGE SET " + 
					logo_path + (ns.getSponsor() != null && !ns.getSponsor().isEmpty() ? ns.getSponsor() : "EVENT") + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + ""  + "\0");
			
			if(ns.getFirstname() == null) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_FirstName*GEOM*TEXT SET " + 
						ns.getSurname().toUpperCase() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET \0");
				TimeUnit.MILLISECONDS.sleep(l);
			}else if(ns.getSurname() == null) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_FirstName*GEOM*TEXT SET " + 
						ns.getFirstname().toUpperCase() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET \0");
				TimeUnit.MILLISECONDS.sleep(l);
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_FirstName*GEOM*TEXT SET " + 
						ns.getFirstname().toUpperCase() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET " + 
						ns.getSurname().toUpperCase() + "\0");
				TimeUnit.MILLISECONDS.sleep(l);
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " + 
					(ns.getSubLine() != null ? ns.getSubLine().toUpperCase() : "")  + "\0");
			TimeUnit.MILLISECONDS.sleep(l);
		}
	}
	
	public void populateNameSuperPlayer(PrintWriter print_writer, String viz_scene, int playerId, String captainWicketKeeper, String Photo, List<Player> plyr, 
			Match match, String broadcaster, KabaddiService kabaddiservice, Configurations config, int whichSide) throws InterruptedException {
		if (match == null) {
			this.status = "ERROR: Match is null";
		} else {
			String Home_or_Away = "";
			Player player = kabaddiservice.getAllPlayer().stream().filter(plyrs -> plyrs.getPlayerId() == playerId).findAny().orElse(null);
			Team team = kabaddiservice.getTeams().stream().filter(tms -> tms.getTeamId() == player.getTeamId()).findAny().orElse(null);
			
			Home_or_Away = team.getTeamName1();
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$Cards$Select_Cards*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 1\0");

			switch (Photo.toUpperCase()) {
			case "WITH_PHOTO":
				if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
							photo_path + team.getTeamBadge() + "\\\\" + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				} else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
							"\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge().toUpperCase() + "\\\\" + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				}
				break;
			case "WITHOUT_PHOTO":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 0\0");
				break;
			}

			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Badge$Side" + whichSide + "$img_Badge*TEXTURE*IMAGE SET " + 
					logo_path + team.getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_FirstName*GEOM*TEXT SET " + 
					player.getFirstname() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*ACTIVE SET " 
					+ (player.getSurname() != null && !player.getSurname().isEmpty() ? "1" : "0") + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET " + 
					(player.getSurname() != null && !player.getSurname().isEmpty() ? player.getSurname() : "")  + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + "" + "\0");
			
			TimeUnit.MILLISECONDS.sleep(4);
			switch (captainWicketKeeper.toUpperCase()) {
			case "CAPTAIN":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " + 
						captainWicketKeeper.toUpperCase() + " - " + Home_or_Away + "\0");
				break;
			case "PLAYER OF THE MATCH":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " + 
						captainWicketKeeper.toUpperCase() + "\0");
				break;
			case "GAME CHANGER":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " + 
						"GAME CHANGER OF THE MATCH" + "\0");
				break;
			case "PLAYER":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " + 
						 Home_or_Away + "\0");
				break;
			}
			TimeUnit.MILLISECONDS.sleep(100);
		}
	}
	
	public void populatePlayerTackle(PrintWriter print_writer, String viz_scene,int playerId, String playerOfMatchOrNot,String Photo,
			List<Player> plyr, Match match, String broadcaster, KabaddiService kabaddiservice, Configurations config,
			int whichSide) throws InterruptedException {
		if (match == null) {
			this.status = "ERROR: Match is null";
		} else {
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Stats$2$"
					+ "Dehighlight$Geom_MaxSize*FUNCTION*Maxsize*DEFAULT_SCALE_X SET 1.2 \0");
			
			Player player = kabaddiservice.getAllPlayer().stream().filter(plyrs -> plyrs.getPlayerId() == playerId).findAny().orElse(null);
			Team team = kabaddiservice.getTeams().stream().filter(tms -> tms.getTeamId() == player.getTeamId()).findAny().orElse(null);
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$Cards$Select_Cards*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 1\0");

			switch (Photo.toUpperCase()) {
			case "WITH_PHOTO":
				if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
							photo_path + team.getTeamBadge() + "\\\\" + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				} else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
							"\\\\" + config.getIpAddress() + "\\\\" + local_photo_path+ team.getTeamBadge().toUpperCase() + "\\\\"+ player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				}
				break;
			case "WITHOUT_PHOTO":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 0\0");
				break;
			}

			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Badge$Side" + whichSide + "$img_Badge*TEXTURE*IMAGE SET " + 
					logo_path + team.getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_FirstName*GEOM*TEXT SET " + 
					player.getFirstname() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*ACTIVE SET " 
					+ (player.getSurname() != null && !player.getSurname().isEmpty() ? "1" : "0") + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET " + 
					(player.getSurname() != null && !player.getSurname().isEmpty() ? player.getSurname() : "")  + "\0");
			
			if(playerOfMatchOrNot.equalsIgnoreCase("DEFENDER_OF_THE_MATCH")) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " + 
						"DEFENDER OF THE MATCH" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
						"" + "\0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " + 
						"TONIGHT" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
						(player.getRole() != null ? player.getRole().toUpperCase() : "")  + "\0");
			}
			
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Title*ACTIVE SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$2$Title*ACTIVE SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$3$Title*ACTIVE SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$4$Title*ACTIVE SET 0\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Stats$1$Dehighlight$"
					+ "txt_Title*GEOM*TEXT SET TACKLES \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Stats$2$Dehighlight$"
					+ "txt_Title*GEOM*TEXT SET TACKLE POINTS\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Stats$3$Dehighlight$"
					+ "txt_Title*GEOM*TEXT SET TACKLE SR\0");
			
			if(Integer.parseInt(team.getTeamApiId()) == Integer.parseInt(match.getApi_Match().getHomeTeam().getTeamApiId())) {
				for(PlayerStats plyrStat : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
					if(Integer.valueOf(plyrStat.getPlayerId()) == Integer.parseInt(player.getPlayerAPIId())) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Stats$1$Dehighlight$"
								+ "txt_Value*GEOM*TEXT SET " + plyrStat.getTackles().get(0).getTotalTackles() + " \0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Stats$2$Dehighlight$"
								+ "txt_Value*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + " \0");
						
						if(plyrStat.getTackles().get(0).getTotalTackles() > 0) {
							double sr_val = ((plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() / 
									(double)plyrStat.getTackles().get(0).getTotalTackles()));
							sr_val = sr_val* 100;
							
							if(sr_val > 0) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
										"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + (int)sr_val + " \0");
							}else {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
										"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + "-" + " \0");
							}
						}else {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
									"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + "-" + " \0");
						}
					}
				}
			}else if(Integer.parseInt(team.getTeamApiId()) == Integer.valueOf(match.getApi_Match().getAwayTeam().getTeamApiId())) {
				for(PlayerStats plyrStat : match.getApi_Match().getAwayTeamStats().getPlayerStats()) {
					if(Integer.valueOf(plyrStat.getPlayerId()) == Integer.parseInt(player.getPlayerAPIId())) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Stats$1$Dehighlight$"
								+ "txt_Value*GEOM*TEXT SET " + plyrStat.getTackles().get(0).getTotalTackles() + " \0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Stats$2$Dehighlight$"
								+ "txt_Value*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + " \0");
						
						if(plyrStat.getTackles().get(0).getTotalTackles() > 0) {
							double sr_val = (((double)plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() / 
									(double)plyrStat.getTackles().get(0).getTotalTackles()) * 100);
							
							if(sr_val > 0) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
										"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + (int)sr_val + " \0");
							}else {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
										"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + "-" + " \0");
							}
						}else {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
									"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + "-" + " \0");
						}
					}
				}
			}
		}
	}
	
	public void populateSuperPoint(PrintWriter print_writer, String viz_scene,int playerId, String superTenOrHighFive,String Photo, Match match, String broadcaster, KabaddiService kabaddiservice, Configurations config,
			int whichSide) {
		if (match == null) {
			this.status = "ERROR: Match is null";
		} else {
			Player player = kabaddiservice.getAllPlayer().stream().filter(plyr -> plyr.getPlayerId() == playerId).findAny().orElse(null);
			
			Team team = kabaddiservice.getTeams().stream().filter(tm -> tm.getTeamId() == player.getTeamId()).findAny().orElse(null);
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_SuperPoints$TopLine$Header$txt_FirstName*GEOM*TEXT SET " + player.getFirstname() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_SuperPoints$TopLine$Header$txt_LastName*GEOM*TEXT SET " + 
					(player.getSurname() != null ? player.getSurname() : "") + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_SuperPoints$TopLine$Header$txt_Info*GEOM*TEXT SET \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_SuperPoints$TopLine$Info$txt-Info1*GEOM*TEXT SET " + 
					(player.getRole() != null ? player.getRole() : "") + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_SuperPoints$TopLine$ImageGrp$Select_Image*FUNCTION*Omo*vis_con SET 1\0");
			
			switch (Photo.toUpperCase()) {
			case "WITH_PHOTO":
				if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_SuperPoints$TopLine$ImageGrp$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
							photo_path + team.getTeamBadge() + "\\\\" + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				} else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_SuperPoints$TopLine$ImageGrp$Select_Image$img_Player*TEXTURE*IMAGE SET " + "\\\\" + 
							config.getIpAddress() + "\\\\" + local_photo_path+ team.getTeamBadge().toUpperCase() + "\\\\"+ player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				}
				break;
			case "WITHOUT_PHOTO":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_SuperPoints$TopLine$ImageGrp$Select_Image*FUNCTION*Omo*vis_con SET 0\0");
				break;
			}
			
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_SuperPoints$TopLine$Badge$img_Badge*TEXTURE*IMAGE SET " 
					+ logo_path + team.getTeamBadge() + "\0");
			
			switch (superTenOrHighFive.toUpperCase()) {
			case "SUPERTEN":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_SuperPoints$Subline$Data$1$txt_Stat*GEOM*TEXT SET " + "RAIDS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_SuperPoints$Subline$Data$2$txt_Stat*GEOM*TEXT SET " + "RAID POINTS" + "\0");
				if(Integer.parseInt(team.getTeamApiId()) == Integer.parseInt(match.getHomeTeam().getTeamApiId())) {
					for(PlayerStats plyrstats : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
						if(plyrstats.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_SuperPoints$Subline$Data$1$txt_Value*GEOM*TEXT SET " + 
									plyrstats.getRaids().get(0).getTotalRaids() + "\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_SuperPoints$Subline$Data$2$txt_Value*GEOM*TEXT SET " + 
									plyrstats.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints()+ "\0");
						}
					}
				}else if(Integer.parseInt(team.getTeamApiId()) == Integer.parseInt(match.getAwayTeam().getTeamApiId())) {
					for(PlayerStats plyrstats : match.getApi_Match().getAwayTeamStats().getPlayerStats()) {
						if(plyrstats.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_SuperPoints$Subline$Data$1$txt_Value*GEOM*TEXT SET " + 
									plyrstats.getRaids().get(0).getTotalRaids() + "\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_SuperPoints$Subline$Data$2$txt_Value*GEOM*TEXT SET " + 
									plyrstats.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
						}
					}
				}
				for(int i=1; i<=3; i++) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_SuperPoints$AnimationWipe$Loop" + i + "$txt_Stat*GEOM*TEXT SET " + "SUPER" + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_SuperPoints$AnimationWipe$Loop" + i + "$txt_Value*GEOM*TEXT SET " + "10" + "\0");
				}
				break;

			case "HIGHFIVE":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_SuperPoints$Subline$Data$1$txt_Stat*GEOM*TEXT SET " + "TACKLES" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_SuperPoints$Subline$Data$2$txt_Stat*GEOM*TEXT SET " + "TACKLE POINTS" + "\0");
				
				if(Integer.parseInt(team.getTeamApiId()) == Integer.parseInt(match.getHomeTeam().getTeamApiId())) {
					for(PlayerStats plyrstats : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
						if(plyrstats.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_SuperPoints$Subline$Data$1$txt_Value*GEOM*TEXT SET " + 
									plyrstats.getTackles().get(0).getTotalTackles()+ "\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_SuperPoints$Subline$Data$2$txt_Value*GEOM*TEXT SET " + 
									plyrstats.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints()+ "\0");
						}
					}
				}else if(Integer.parseInt(team.getTeamApiId()) == Integer.parseInt(match.getAwayTeam().getTeamApiId())) {
					for(PlayerStats plyrstats : match.getApi_Match().getAwayTeamStats().getPlayerStats()) {
						if(plyrstats.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_SuperPoints$Subline$Data$1$txt_Value*GEOM*TEXT SET " + 
									plyrstats.getTackles().get(0).getTotalTackles() + "\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_SuperPoints$Subline$Data$2$txt_Value*GEOM*TEXT SET " + 
									plyrstats.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints()+ "\0");
						}
					}
				}
				for(int i=1; i<=3; i++) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_SuperPoints$AnimationWipe$Loop" + i + "$txt_Stat*GEOM*TEXT SET " + "HIGH  -" + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_SuperPoints$AnimationWipe$Loop" + i + "$txt_Value*GEOM*TEXT SET " + "5" + "\0");
				}
				break;
			}
		}
	}
	
	public void populateThisSeriesStats(PrintWriter print_writer,List<PlayerPreMatchData> playerPreMatchData,String viz_scene,int playerId, String raiderOrDefender,String withOrWithoutPhoto, Match match, String broadcaster, KabaddiService kabaddiservice, Configurations config,
			String whatToProcess, int whichSide) {
		if (match == null) {
			this.status = "ERROR: Match is null";
		} else {
			double sr_val = 0;
			
			List<PlayerPreMatchData> pastAndCurrData = KabaddiFunctions.getPastAndCurrentMatchData(playerPreMatchData, match, kabaddiservice);
			Player player = kabaddiservice.getAllPlayer().stream().filter(plyr->plyr.getPlayerId() == playerId).findAny().orElse(null);
			Team team = kabaddiservice.getTeams().stream().filter(tm->tm.getTeamId() == player.getTeamId()).findAny().orElse(null);
			
			PlayerPreMatchData pmData = pastAndCurrData.stream().filter(pdata->pdata.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())).findAny().orElse(null);
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$Cards$Select_Cards*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 1\0");

			switch (withOrWithoutPhoto.toUpperCase()) {
			case "WITH_PHOTO":
				if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
							photo_path + team.getTeamBadge() + "\\\\" + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				} else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
							"\\\\" + config.getIpAddress() + "\\\\" + local_photo_path+ team.getTeamBadge().toUpperCase() + "\\\\"+ player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				}
				break;
			case "WITHOUT_PHOTO":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 0\0");
				break;
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Badge$Side" + whichSide + "$img_Badge*TEXTURE*IMAGE SET " + 
					logo_path + team.getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_FirstName*GEOM*TEXT SET " + 
					player.getFirstname() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*ACTIVE SET " 
					+ (player.getSurname() != null && !player.getSurname().isEmpty() ? "1" : "0") + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET " + 
					(player.getSurname() != null && !player.getSurname().isEmpty() ? player.getSurname() : "")  + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + "" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " + 
					match.getTournament() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Title*ACTIVE SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$2$Title*ACTIVE SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$3$Title*ACTIVE SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$4$Title*ACTIVE SET 0\0");
			
			switch(raiderOrDefender.toUpperCase()) {
			case "RAIDER":
				switch(whatToProcess.toUpperCase()) {
				case "POPULATE-L3-THIS_SERIES_HOME":
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide +
							"$Select_Subline$1$Stats$1*TRANSFORMATION*POSITION*X SET 0.0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
							"$Select_Subline$1$Stats$1$Dehighlight$txt_Title*GEOM*TEXT SET MATCHES \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
							"$Select_Subline$1$Stats$2$Dehighlight$txt_Title*GEOM*TEXT SET RAID POINTS \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
							"$Select_Subline$1$Stats$3$Dehighlight$txt_Title*GEOM*TEXT SET RAID SR \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
							"$Select_Subline$1$Stats$4$Dehighlight$txt_Title*GEOM*TEXT SET SUPER 10s \0");
					if(pmData.getTotalRaids()>0) {
						sr_val = ((double)  pmData.getTotalRaidPoints()/(double) pmData.getTotalRaids())* 100;
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
								"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + (int)sr_val+ " \0");
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
								"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + "-"+ " \0");
					}
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Stats$1$"
							+ "Dehighlight$txt_Value*GEOM*TEXT SET " + pmData.getMatches() + " \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Stats$2$"
							+ "Dehighlight$txt_Value*GEOM*TEXT SET " + pmData.getTotalRaidPoints() + " \0");
					if(pmData.getSuperTen()>0) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
								"$Select_Subline$1$Stats$4$Dehighlight$txt_Value*GEOM*TEXT SET " + pmData.getSuperTen() + " \0");
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
								"$Select_Subline$1$Stats$4$Dehighlight$txt_Value*GEOM*TEXT SET " + "-" + " \0");
					}
					break;
				case "POPULATE-L3-THIS_SERIES_SUPER_RAIDS_TACKLES":
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
							"$Select_Subline$1$Stats$1$Dehighlight$txt_Title*GEOM*TEXT SET RAID POINTS \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
							"$Select_Subline$1$Stats$2$Dehighlight$txt_Title*GEOM*TEXT SET RAID SR \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
							"$Select_Subline$1$Stats$3$Dehighlight$txt_Title*GEOM*TEXT SET SUPER RAIDS \0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
							"$Select_Subline$1$Stats$1$Dehighlight$txt_Value*GEOM*TEXT SET " + 
							pmData.getTotalRaidPoints() + " \0");
					if(pmData.getTotalRaids()>0) {
						sr_val = ((double)  pmData.getTotalRaidPoints()/(double) pmData.getTotalRaids())* 100;
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
								"$Select_Subline$1$Stats$2$Dehighlight$txt_Value*GEOM*TEXT SET " + (int)sr_val+ " \0");
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
								"$Select_Subline$1$Stats$2$Dehighlight$txt_Value*GEOM*TEXT SET " + "-"+ " \0");
					}
					if(pmData.getSuperRaids()>0) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
								"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + pmData.getSuperRaids() + " \0");
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
								"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + "-" + " \0");
					}
					break;
				}
				break;
				
			case "DEFENDER":
				switch(whatToProcess.toUpperCase()) {
				case "POPULATE-L3-THIS_SERIES_HOME":
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide +
							"$Select_Subline$1$Stats$1*TRANSFORMATION*POSITION*X SET 0.0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
							"$Select_Subline$1$Stats$1$Dehighlight$txt_Title*GEOM*TEXT SET MATCHES \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
							"$Select_Subline$1$Stats$2$Dehighlight$txt_Title*GEOM*TEXT SET TACKLE POINTS \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
							"$Select_Subline$1$Stats$3$Dehighlight$txt_Title*GEOM*TEXT SET TACKLE SR \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
							"$Select_Subline$1$Stats$4$Dehighlight$txt_Title*GEOM*TEXT SET HIGH-5s \0");
					if(pmData.getTotalTackles()>0) {
						sr_val = ((double)pmData.getTotalTacklePoints()/(double)pmData.getTotalTackles())*100;
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
								"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + (int)sr_val + " \0");
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
								"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + "-" + " \0");
					}
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Stats$1$"
							+ "Dehighlight$txt_Value*GEOM*TEXT SET " + pmData.getMatches() + " \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Stats$2$"
							+ "Dehighlight$txt_Value*GEOM*TEXT SET " + pmData.getTotalTacklePoints() + " \0");
					if(pmData.getHighFive() > 0) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
								"$Select_Subline$1$Stats$4$Dehighlight$txt_Value*GEOM*TEXT SET " + pmData.getHighFive() + " \0");
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
								"$Select_Subline$1$Stats$4$Dehighlight$txt_Value*GEOM*TEXT SET " +"-" + " \0");
					}
					break;
				case "POPULATE-L3-THIS_SERIES_SUPER_RAIDS_TACKLES":
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
							"$Select_Subline$1$Stats$1$Dehighlight$txt_Title*GEOM*TEXT SET TACKLE POINTS \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
							"$Select_Subline$1$Stats$2$Dehighlight$txt_Title*GEOM*TEXT SET TACKLE SR \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
							"$Select_Subline$1$Stats$3$Dehighlight$txt_Title*GEOM*TEXT SET SUPER TACKLES \0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Stats$1$"
							+ "Dehighlight$txt_Value*GEOM*TEXT SET " + pmData.getTotalTacklePoints() + " \0");
					
					if(pmData.getTotalTackles()>0) {
						sr_val = ((double)pmData.getTotalTacklePoints()/(double)pmData.getTotalTackles())*100;
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
								"$Select_Subline$1$Stats$2$Dehighlight$txt_Value*GEOM*TEXT SET " + (int)sr_val + " \0");
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
								"$Select_Subline$1$Stats$2$Dehighlight$txt_Value*GEOM*TEXT SET " + "-" + " \0");
					}
					if(pmData.getSuperTackle() > 0) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
								"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + pmData.getSuperTackle() + " \0");
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
								"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " +"-" + " \0");
					}
					break;
				}
				break;
			}
		}
	}
	
	public void populatePlayerRaid(PrintWriter print_writer, String viz_scene, int playerId, String playerOfMatchOrNot, String Photo,List<Player> plyr, Match match, 
			String broadcaster, KabaddiService kabaddiservice, Configurations config, int whichSide) throws InterruptedException {
		if (match == null) {
			this.status = "ERROR: Match is null";
		} else {
			
			Player player = kabaddiservice.getAllPlayer().stream().filter(plyrs -> plyrs.getPlayerId() == playerId).findAny().orElse(null);
			Team team = kabaddiservice.getTeams().stream().filter(tms -> tms.getTeamId() == player.getTeamId()).findAny().orElse(null);
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$Cards$Select_Cards*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 1\0");

			switch (Photo.toUpperCase()) {
			case "WITH_PHOTO":
				if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
							photo_path + team.getTeamBadge() + "\\\\" + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				} else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
							"\\\\" + config.getIpAddress() + "\\\\" + local_photo_path+ team.getTeamBadge().toUpperCase() + "\\\\"+ player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				}
				break;
			case "WITHOUT_PHOTO":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 0\0");
				break;
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Badge$Side" + whichSide + "$img_Badge*TEXTURE*IMAGE SET " + 
					logo_path + team.getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_FirstName*GEOM*TEXT SET " + 
					player.getFirstname() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*ACTIVE SET " 
					+ (player.getSurname() != null && !player.getSurname().isEmpty() ? "1" : "0") + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET " + 
					(player.getSurname() != null && !player.getSurname().isEmpty() ? player.getSurname() : "")  + "\0");
			
			if(playerOfMatchOrNot.equalsIgnoreCase("RAIDER_OF_THE_MATCH")) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " + 
						"RAIDER OF THE MATCH" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
						"" + "\0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " + 
						"TONIGHT" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
						(player.getRole() != null ? player.getRole().toUpperCase() : "")  + "\0");
			}
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Title*ACTIVE SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$2$Title*ACTIVE SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$3$Title*ACTIVE SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$4$Title*ACTIVE SET 0\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
					"$Select_Subline$1$Stats$1$Dehighlight$txt_Title*GEOM*TEXT SET RAIDS \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
					"$Select_Subline$1$Stats$2$Dehighlight$txt_Title*GEOM*TEXT SET RAID POINTS\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
					"$Select_Subline$1$Stats$3$Dehighlight$txt_Title*GEOM*TEXT SET RAID SR\0");
			
			if(Integer.parseInt(team.getTeamApiId()) == Integer.parseInt(match.getApi_Match().getHomeTeam().getTeamApiId())) {
				for(PlayerStats plyrStat : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
					if(Integer.valueOf(plyrStat.getPlayerId()) == Integer.parseInt(player.getPlayerAPIId())) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Stats$1$"
								+ "Dehighlight$txt_Value*GEOM*TEXT SET " + plyrStat.getRaids().get(0).getTotalRaids() + " \0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Stats$2$"
								+ "Dehighlight$txt_Value*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + " \0");
						
						if(plyrStat.getRaids().get(0).getTotalRaids() > 0) {
							double sr_val = (((double)plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() / 
									(double)plyrStat.getRaids().get(0).getTotalRaids()) * 100);
							
							if(sr_val > 0) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
										"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + (int)sr_val + " \0");
							}else {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
										"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + "-" + " \0");
							}
						}else {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
									"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + "-" + " \0");
						}
					}
				}
			}else if(Integer.parseInt(team.getTeamApiId()) == Integer.parseInt(match.getApi_Match().getAwayTeam().getTeamApiId())) {
				for(PlayerStats plyrStat : match.getApi_Match().getAwayTeamStats().getPlayerStats()) {
					if(Integer.valueOf(plyrStat.getPlayerId()) == Integer.parseInt(player.getPlayerAPIId())) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Stats$1$"
								+ "Dehighlight$txt_Value*GEOM*TEXT SET " + plyrStat.getRaids().get(0).getTotalRaids() + " \0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Stats$2$"
								+ "Dehighlight$txt_Value*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + " \0");
						
						if(plyrStat.getRaids().get(0).getTotalRaids() > 0) {
							double sr_val = (((double)plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() / 
									(double)plyrStat.getRaids().get(0).getTotalRaids()) * 100);
							
							if(sr_val > 0) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
										"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + (int)sr_val+ " \0");
							}else {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
										"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + "-" + " \0");
							}
						}else {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
									"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + "-" + " \0");
						}
					}
				}
			}
		}
	}
	
	public void populatePlayerAllRound(PrintWriter print_writer, String viz_scene,int playerId, String playerOfMatchOrNot,String Photo,
			List<Player> plyr, Match match, String broadcaster, KabaddiService kabaddiservice, Configurations config,
			int whichSide) throws InterruptedException {
		if (match == null) {
			this.status = "ERROR: Match is null";
		} else {
			
			Player player = kabaddiservice.getAllPlayer().stream().filter(plyrs -> plyrs.getPlayerId() == playerId).findAny().orElse(null);
			Team team = kabaddiservice.getTeams().stream().filter(tms -> tms.getTeamId() == player.getTeamId()).findAny().orElse(null);
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Stats$1*TRANSFORMATION*POSITION*X SET 23.0\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$Cards$Select_Cards*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 1\0");

			switch (Photo.toUpperCase()) {
			case "WITH_PHOTO":
				if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
							photo_path + team.getTeamBadge() + "\\\\" + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				} else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
							"\\\\" + config.getIpAddress() + "\\\\" + local_photo_path+ team.getTeamBadge().toUpperCase() + "\\\\"+ player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				}
				break;
			case "WITHOUT_PHOTO":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 0\0");
				break;
			}

			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Badge$Side" + whichSide + "$img_Badge*TEXTURE*IMAGE SET " + 
					logo_path + team.getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_FirstName*GEOM*TEXT SET " + 
					player.getFirstname() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*ACTIVE SET " 
					+ (player.getSurname() != null && !player.getSurname().isEmpty() ? "1" : "0") + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET " + 
					(player.getSurname() != null && !player.getSurname().isEmpty() ? player.getSurname() : "")  + "\0");
			
			if(playerOfMatchOrNot.equalsIgnoreCase("ALLROUNDER_OF_THE_MATCH")) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " + 
						"ALL-ROUNDER OF THE MATCH" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
						"" + "\0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " + 
						"TONIGHT" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
						(player.getRole() != null ? player.getRole().toUpperCase() : "")  + "\0");
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Title*ACTIVE SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$2$Title*ACTIVE SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$3$Title*ACTIVE SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$4$Title*ACTIVE SET 0\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
					"$Select_Subline$1$Stats$1$Dehighlight$txt_Title*GEOM*TEXT SET RAIDS\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
					"$Select_Subline$1$Stats$2$Dehighlight$txt_Title*GEOM*TEXT SET RAID POINTS\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
					"$Select_Subline$1$Stats$3$Dehighlight$txt_Title*GEOM*TEXT SET TACKLES\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + 
					"$Select_Subline$1$Stats$4$Dehighlight$txt_Title*GEOM*TEXT SET TACKLE POINTS\0");
			
			if(Integer.parseInt(team.getTeamApiId()) == Integer.parseInt(match.getApi_Match().getHomeTeam().getTeamApiId())) {
				for(PlayerStats plyrStat : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
					if(Integer.valueOf(plyrStat.getPlayerId()) == Integer.parseInt(player.getPlayerAPIId())) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Stats$1$"
								+ "Dehighlight$txt_Value*GEOM*TEXT SET " + plyrStat.getRaids().get(0).getTotalRaids() + " \0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Stats$2$"
								+ "Dehighlight$txt_Value*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + " \0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Stats$3$"
								+ "Dehighlight$txt_Value*GEOM*TEXT SET " + plyrStat.getTackles().get(0).getTotalTackles() + " \0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Stats$4$"
								+ "Dehighlight$txt_Value*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + " \0");
					}
				}
			}else if(Integer.parseInt(team.getTeamApiId()) == Integer.parseInt(match.getApi_Match().getAwayTeam().getTeamApiId())) {
				for(PlayerStats plyrStat : match.getApi_Match().getAwayTeamStats().getPlayerStats()) {
					if(Integer.valueOf(plyrStat.getPlayerId()) == Integer.parseInt(player.getPlayerAPIId())) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Stats$1$"
								+ "Dehighlight$txt_Value*GEOM*TEXT SET " + plyrStat.getRaids().get(0).getTotalRaids() + " \0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Stats$2$"
								+ "Dehighlight$txt_Value*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + " \0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Stats$3$"
								+ "Dehighlight$txt_Value*GEOM*TEXT SET " + plyrStat.getTackles().get(0).getTotalTackles() + " \0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + whichSide + "$Select_Subline$1$Stats$4$"
								+ "Dehighlight$txt_Value*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + " \0");
					}
				}
			}
		}
	}
	
	public void populateLtScoreLine(PrintWriter print_writer,String viz_scene, Match match, String session_selected_broadcaster,List<VariousText> vt,
			int whichSide) throws InterruptedException, IOException, SAXException, ParserConfigurationException, FactoryConfigurationError
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			
			if(match.getClock().getMatchHalves().equalsIgnoreCase(KabaddiUtil.FIRST)) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$TopHeader$Texts$Side" + whichSide + "$txt_MatchNumber*GEOM*TEXT SET " 
						+ match.getMatchIdent() + " - 1st HALF" + "\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase(KabaddiUtil.SECOND)) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$TopHeader$Texts$Side" + whichSide + "$txt_MatchNumber*GEOM*TEXT SET " 
						+ match.getMatchIdent() + " - 2nd HALF" + "\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("extra1")) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$TopHeader$Texts$Side" + whichSide + "$txt_MatchNumber*GEOM*TEXT SET " 
						+ match.getMatchIdent() + " - ET 1" + "\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("extra2")) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$TopHeader$Texts$Side" + whichSide + "$txt_MatchNumber*GEOM*TEXT SET " 
						+ match.getMatchIdent() + " - ET 2" + "\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("half")) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$TopHeader$Texts$Side" + whichSide + "$txt_MatchNumber*GEOM*TEXT SET " 
						+ match.getMatchIdent() + " - HALF TIME" + "\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("full")) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$TopHeader$Texts$Side" + whichSide + "$txt_MatchNumber*GEOM*TEXT SET " 
						+ match.getMatchIdent() + " - FULL TIME" + "\0");
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Main$Teams$Team1$Side" + whichSide + "$Badge$img_Badge*TEXTURE*IMAGE SET " 
					+ logo_path + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Main$Teams$Team2$Side" + whichSide + "$Badge$img_Badge*TEXTURE*IMAGE SET " 
					+ logo_path + match.getAwayTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Main$Teams$Team1$Side" + whichSide + "$txt_FirstName*GEOM*TEXT SET " + 
					match.getHomeTeam().getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Main$Teams$Team1$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET " + 
					match.getHomeTeam().getTeamName3() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Main$Teams$Team2$Side" + whichSide + "$txt_FirstName*GEOM*TEXT SET " + 
					match.getAwayTeam().getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Main$Teams$Team2$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET " + 
					match.getAwayTeam().getTeamName3() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Main$Seperator$Side" + whichSide + "$txt_Separator*GEOM*TEXT SET " + "-" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Main$Seperator$Side" + whichSide + "$txt_Score1*GEOM*TEXT SET " + match.getHomeTeamScore() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Main$Seperator$Side" + whichSide + "$txt_Score2*GEOM*TEXT SET " + match.getAwayTeamScore() + "\0");
			
			for(VariousText vartext : vt) {
				if(vartext.getVariousType().equalsIgnoreCase("LtScoreLineFooter") && vartext.getUseThis().toUpperCase().equalsIgnoreCase(KabaddiUtil.YES)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Info$Text$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
							vartext.getVariousText() + "\0");
				}else if(vartext.getVariousType().equalsIgnoreCase("LtScoreLineFooter") && vartext.getUseThis().toUpperCase().equalsIgnoreCase(KabaddiUtil.NO)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Info$Text$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
							match.getVenueName().toUpperCase() + "\0");
				}
			}
		}
	}
	
	public void populateLtMatchId(PrintWriter print_writer,String viz_scene, Match match, String session_selected_broadcaster,List<VariousText> vt,
			int whichSide) throws InterruptedException, IOException, SAXException, ParserConfigurationException, FactoryConfigurationError
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$TopHeader$Texts$Side" + whichSide + "$txt_MatchNumber*GEOM*TEXT SET " 
					+ match.getMatchIdent() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Main$Teams$Team1$Side" + whichSide + "$Badge$img_Badge*TEXTURE*IMAGE SET " 
					+ logo_path + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Main$Teams$Team2$Side" + whichSide + "$Badge$img_Badge*TEXTURE*IMAGE SET " 
					+ logo_path + match.getAwayTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Main$Teams$Team1$Side" + whichSide + "$txt_FirstName*GEOM*TEXT SET " + 
					match.getHomeTeam().getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Main$Teams$Team1$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET " + 
					match.getHomeTeam().getTeamName3() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Main$Teams$Team2$Side" + whichSide + "$txt_FirstName*GEOM*TEXT SET " + 
					match.getAwayTeam().getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Main$Teams$Team2$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET " + 
					match.getAwayTeam().getTeamName3() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Main$Seperator$Side" + whichSide + "$txt_Separator*GEOM*TEXT SET " + "v" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Main$Seperator$Side" + whichSide + "$txt_Score1*GEOM*TEXT SET " + "" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Main$Seperator$Side" + whichSide + "$txt_Score2*GEOM*TEXT SET " + "" + "\0");
			
			for(VariousText vartext : vt) {
				if(vartext.getVariousType().equalsIgnoreCase("LtMatchIdentFooter") && vartext.getUseThis().toUpperCase().equalsIgnoreCase(KabaddiUtil.YES)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Info$Text$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
							vartext.getVariousText() + "\0");
				}else if(vartext.getVariousType().equalsIgnoreCase("LtMatchIdentFooter") && vartext.getUseThis().toUpperCase().equalsIgnoreCase(KabaddiUtil.NO)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Info$Text$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
							match.getVenueName().toUpperCase() + "\0");
				}
			}
		}
	}
	
	public void populateLTMatchPromo(PrintWriter print_writer,String viz_scene,String data, Fixture fixture, Match match, String session_selected_broadcaster, 
			List<Ground> ground,int whichSide) 
			throws InterruptedException, IOException, SAXException, ParserConfigurationException, FactoryConfigurationError
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			
			String Date = "";
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Main$Teams$Team1$Side" + whichSide + "$Badge$img_Badge*TEXTURE*IMAGE SET " 
					+ logo_path + fixture.getHome_Team().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Main$Teams$Team2$Side" + whichSide + "$Badge$img_Badge*TEXTURE*IMAGE SET " 
					+ logo_path + fixture.getAway_Team().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Main$Teams$Team1$Side" + whichSide + "$txt_FirstName*GEOM*TEXT SET " + 
					fixture.getHome_Team().getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Main$Teams$Team1$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET " + 
					fixture.getHome_Team().getTeamName3() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Main$Teams$Team2$Side" + whichSide + "$txt_FirstName*GEOM*TEXT SET " + 
					fixture.getAway_Team().getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Main$Teams$Team2$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET " + 
					fixture.getAway_Team().getTeamName3() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Main$Seperator$Side" + whichSide + "$txt_Separator*GEOM*TEXT SET " + "v" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Main$Seperator$Side" + whichSide + "$txt_Score1*GEOM*TEXT SET " + "" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Main$Seperator$Side" + whichSide + "$txt_Score2*GEOM*TEXT SET " + "" + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$TopHeader$Texts$Side" + whichSide + "$txt_MatchNumber*GEOM*TEXT SET " 
					+ (fixture.getMatchnumber() < 10 ? "MATCH " + fixture.getMatchnumber() : fixture.getMatchfilename().toUpperCase()) + "\0");
			
			Calendar cal = Calendar.getInstance();
			cal.add(Calendar.DATE, +1);
			Date =  new SimpleDateFormat("dd-MM-yyyy").format(cal.getTime());
			if(fixture.getDate().equalsIgnoreCase(Date)) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Info$Text$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
						(data.toUpperCase().equalsIgnoreCase("WITH_TIME") ? "TOMORROW " + "AT " + fixture.getTime() : "TOMORROW" )
						 + " - FROM " + ground.get(fixture.getVenue()-1).getFullname() + "\0");
			}else {
				cal.add(Calendar.DATE, -1);
				Date =  new SimpleDateFormat("dd-MM-yyyy").format(cal.getTime());
				if(fixture.getDate().equalsIgnoreCase(Date)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Info$Text$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " 
							+ (data.toUpperCase().equalsIgnoreCase("WITH_TIME") ? "COMING UP AT " + fixture.getTime() : "COMING UP NEXT" ) + "\0");
				}else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Info$Text$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " 
							+ KabaddiFunctions.ordinal(Integer.valueOf(fixture.getDate().split("-")[0].replaceFirst("0", ""))) + " " 
							+ Month.of(Integer.valueOf(fixture.getDate().split("-")[1])) + (data.toUpperCase().equalsIgnoreCase("WITH_TIME") ? " AT " 
							+ fixture.getTime() : "") + " - FROM " + ground.get(fixture.getVenue()-1).getFullname() + "\0");
				}
			}
		}
	}
	
	public void setPositionOfLT(PrintWriter print_writer,String whatToProcess,int WhichSide,int subline)
	{
		String LT_Position_1 = "",LT_Position_2 = "",LT_Position_3 = "",ltWhichContainer = "";
		
		if(scorebug.isScorebug_on_screen() == true || scorebug.isScorebug_ident_on_screen() == true) {
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$Position_With_Infobar*TRANSFORMATION*POSITION*Y SET 50.0 \0");
		}else {
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Mini_Standings$Position_With_Infobar*TRANSFORMATION*POSITION*Y SET 0.0 \0");
		}
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Position_With_Infobar*TRANSFORMATION*POSITION*Y SET 0.0 \0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Ident$Position_With_Infobar*TRANSFORMATION*POSITION*Y SET 0.0 \0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Last_5_raids$Position_With_Infobar*TRANSFORMATION*POSITION*Y SET 0.0 \0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_LeaderBoard$Position_With_Infobar*TRANSFORMATION*POSITION*Y SET 0.0 \0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LT_Substitute$Position_With_Infobar*TRANSFORMATION*POSITION*Y SET 0.0 \0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_SuperPoints$Position_With_Infobar*TRANSFORMATION*POSITION*Y SET 0.0 \0");
		
		switch (whatToProcess.toUpperCase()) {
		case "POPULATE-LT-SCORELINE": case "POPULATE-LT-MATCHID": case "POPULATE-LT_MATCH_PROMO": case "POPULATE-L3-PLAYER_LAST_FIVE_RAID_IN_MATCH":
		case "POPULATE-LT-LEADERBOARD": case "POPULATE-L3-SUB": case "POPULATE-MINI-POINTS_TABLE": case "POPULATE-MINI-AS_STANDING": 
		case "POPULATE-L3-SUPER_POINT":
			break;
		default:
			switch (subline) {
			case 0:
				LT_Position_1 = "0.0"; 
				LT_Position_2 = "0.0";
				LT_Position_3 = "-25.0";
				break;
			case 1:
				LT_Position_1 = "20.0";
				LT_Position_2 = "20.0";
				LT_Position_3 = "-35.0";
				break;
			case 2:
				LT_Position_1 = "40.0";
				LT_Position_2 = "40.0";
				LT_Position_3 = "-35.0";
				break;
			case 3:
				LT_Position_1 = "60.0";
				LT_Position_2 = "60.0";
				LT_Position_3 = "-35.0";
				break;
			case 4:
				LT_Position_1 = "80.0";
				LT_Position_2 = "80.0";
				LT_Position_3 = "-35.0";
				break;	
			}
			
			ltWhichContainer = "$gfx_LowerThirds";
			if(WhichSide == 1) {
				//DYNAMIC
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*" + ltWhichContainer + "$Overall_Position_Y_In_Out*ANIMATION*KEY*$PosY_Out*VALUE*Y SET " + LT_Position_1 + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*" + ltWhichContainer + "$Overall_Position_Y_In_Out$Subline$Geom_InfoBase_Height*ANIMATION*KEY"
						+ "*$Base_Out*VALUE SET " + LT_Position_2 + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*" + ltWhichContainer + "$Subline*ANIMATION*KEY*$PosY_Out*VALUE*Y SET " + LT_Position_3 + "\0");
				
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*" + ltWhichContainer + "$Overall_Position_Y_In_Out*ANIMATION*KEY*$PosY_In*VALUE*Y SET " + 
						LT_Position_1 + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*" + ltWhichContainer + "$Overall_Position_Y_In_Out*ANIMATION*KEY*$PosY_Change1*VALUE*Y SET " + 
						LT_Position_1 + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*" + ltWhichContainer + "$Overall_Position_Y_In_Out*ANIMATION*KEY*$PosY_Change2*VALUE*Y SET " + 
						LT_Position_1 + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*" + ltWhichContainer + "$Overall_Position_Y_In_Out$Subline$Geom_InfoBase_Height"
						+ "*ANIMATION*KEY*$Base_In*VALUE SET " + LT_Position_2 + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*" + ltWhichContainer + "$Overall_Position_Y_In_Out$Subline$Geom_InfoBase_Height"
						+ "*ANIMATION*KEY*$Base_Change1*VALUE SET " + LT_Position_2 + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*" + ltWhichContainer + "$Overall_Position_Y_In_Out$Subline$Geom_InfoBase_Height"
						+ "*ANIMATION*KEY*$Base_Change2*VALUE SET " + LT_Position_2 + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*" + ltWhichContainer + "$Subline*ANIMATION*KEY*$PosY_In*VALUE*Y SET " + LT_Position_3 + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*" + ltWhichContainer + "$Subline*ANIMATION*KEY*$PosY_1*VALUE*Y SET " + LT_Position_3 + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*" + ltWhichContainer + "$Subline*ANIMATION*KEY*$PosY_2*VALUE*Y SET " + LT_Position_3 + "\0");
				
			}else if(WhichSide == 2) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*" + ltWhichContainer + "$Overall_Position_Y_In_Out*ANIMATION*KEY*$PosY_Change2*VALUE*Y SET " + 
						LT_Position_1 + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*" + ltWhichContainer + "$Overall_Position_Y_In_Out$Subline$Geom_InfoBase_Height"
						+ "*ANIMATION*KEY*$Base_Change2*VALUE SET " + LT_Position_2 + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*" + ltWhichContainer + "$Subline*ANIMATION*KEY*$PosY_2*VALUE*Y SET " + LT_Position_3 + "\0");
			}
			break;
		}

	}
	
	public void HideAndShowL3rdSubStrapContainers(PrintWriter print_writer,int WhichSide)
	{
		if(WhichSide == 1) {
			containerName = "$Change_Out";
		}else if(WhichSide == 2) {
			containerName = "$Change_In";
		}
				
		//Show number of sublines
		for(int i=1; i<=10; i++) {
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide +
					"$Select_Subline$1$Stat$" + lowerThird.getHighlight_Dehighlight() + "$fig_" + i + "*ACTIVE SET 0 \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide +
					"$Select_Subline$2$Stat$" + lowerThird.getHighlight_Dehighlight() + "$fig_" + i + "*ACTIVE SET 0 \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide +
					"$Select_Subline$3$Stat$" + lowerThird.getHighlight_Dehighlight() + "$fig_" + i + "*ACTIVE SET 0 \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide +
					"$Select_Subline$4$Stat$" + lowerThird.getHighlight_Dehighlight() + "$fig_" + i + "*ACTIVE SET 0 \0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide + 
					containerName + "$Select_Subline$2$Stat$" + lowerThird.getHighlight_Dehighlight() + "$fig_" + 
					i + "*FUNCTION*Maxsize*DEFAULT_SCALE_X SET 0.28\0");
		}
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide + 
				"$Select_Subline*FUNCTION*Omo*vis_con SET " + lowerThird.getNumberOfSubLines() + "\0");
		
		if(lowerThird.getNumberOfSubLines() == 4) {
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide +
					"$Select_Subline$2$Stat*ACTIVE SET 1 \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide +
					"$Select_Subline$3$Stat*ACTIVE SET 1 \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide +
					"$Select_Subline$4$Stat*ACTIVE SET 1 \0");
		}else if(lowerThird.getNumberOfSubLines() == 3) {
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide +
					"$Select_Subline$2$Stat*ACTIVE SET 1 \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide +
					"$Select_Subline$3$Stat*ACTIVE SET 1 \0");
		}else if(lowerThird.getNumberOfSubLines() == 2) {
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide +
					"$Select_Subline$2$Stat*ACTIVE SET 1 \0");
		}
		
		for(int iSubLine = 1; iSubLine <= lowerThird.getNumberOfSubLines(); iSubLine++) {
			
			//HIDE AND SHOW TITLE
			if(lowerThird.getTitlesText() != 0) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide + 
						"$Select_Subline$1$Title$Select_Highlight*FUNCTION*Omo*vis_con SET 0\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide +
						"$Select_Subline$" + iSubLine + "$Title*ACTIVE SET 1\0");
				
				for(int iTitle = 1; iTitle <= lowerThird.getTitlesText(); iTitle++) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide + "$Select_Subline$"
							+ iSubLine + "$Title$" + lowerThird.getHighlight_Dehighlight() + "$txt_" + iTitle + "*ACTIVE SET 1 \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide + "$Select_Subline$"
							+ iSubLine + "$Title$" + lowerThird.getHighlight_Dehighlight() + "$txt_" + iTitle + "*TRANSFORMATION*POSITION*X SET " 
							+ lowerThird.getPosition()[iTitle-1] + " \0");
				}
				//Hide number of Titles on each strap
				for(int iTitle = lowerThird.getTitlesText() + 1; iTitle <= 10; iTitle++) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide + "$Select_Subline$" 
							+ iSubLine + "$Title$" + lowerThird.getHighlight_Dehighlight() + "$txt_" + iTitle + "*ACTIVE SET 0 \0");
				}
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide +
						"$Select_Subline$" + iSubLine + "$Title*ACTIVE SET 0 \0");
			}
			
			System.out.println("lowerThird.getStatText() = " + lowerThird.getTextStat());
			// HIDE AND SHOW STAT
			if(lowerThird.getTextStat() != 0) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide + 
						"$Select_Subline$2$Stat$Select_Highlight*FUNCTION*Omo*vis_con SET 0\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide +
						"$Select_Subline$"+ iSubLine + "$Stat*ACTIVE SET 1 \0");
				for(int iStats = 1; iStats <= lowerThird.getTextStat(); iStats++) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide + "$Select_Subline$" 
							+ iSubLine + "$Stat$" + lowerThird.getHighlight_Dehighlight() + "$fig_" + iStats + "*ACTIVE SET 1 \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide + "$Select_Subline$" 
							+ iSubLine + "$Stat$" + lowerThird.getHighlight_Dehighlight() + "$fig_" + iStats + "*TRANSFORMATION*POSITION*X SET " 
							+ lowerThird.getPosition()[iStats-1] + " \0");
				}
				//Hide number of Titles on each strap
				for(int iStats = lowerThird.getTextStat() + 1; iStats <= 10; iStats++) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide + "$Select_Subline$" 
							+ iSubLine + "$Stat$" + lowerThird.getHighlight_Dehighlight() + "$fig_" + iStats + "*ACTIVE SET 0 \0");
				}
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide +
						"$Select_Subline$"+ iSubLine + "$Stat*ACTIVE SET 0 \0");
			}
			
			// HIDE AND SHOW STATS
			if(lowerThird.getStatsText() != 0) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide +
						"$Select_Subline$1$Stats$1*TRANSFORMATION*POSITION*X SET 50.0\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide +
						"$Select_Subline$1$Stats$2$Dehighlight$Geom_MaxSize*FUNCTION*Maxsize*DEFAULT_SCALE_X SET 1.0 \0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide +
						"$Select_Subline$"+ iSubLine + "$Stats*ACTIVE SET 1 \0");
				for(int iStats = 1; iStats <= lowerThird.getStatsText(); iStats++) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide +
							"$Select_Subline$"+ iSubLine + "$Stats$" + iStats + "*ACTIVE SET 1 \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide + "$Select_Subline$" + 
							iSubLine + "$Stats$" + iStats + "$Select_Highlight*FUNCTION*Omo*vis_con SET 0\0");
				}
				//Hide number of Titles on each strap
				for(int iStats = lowerThird.getStatsText() + 1; iStats <= 4; iStats++) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide +
							"$Select_Subline$"+ iSubLine + "$Stats$" + iStats + "*ACTIVE SET 0 \0");
				}
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide +
						"$Select_Subline$"+ iSubLine + "$Stats*ACTIVE SET 0 \0");
			}
			
			//Show Left on each strap
			if(lowerThird.getLeftText() != 0 &&  lowerThird.getLeftText() > 0) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide +
						"$Select_Subline$"+ iSubLine + "$Left*ACTIVE SET 1 \0");
			} else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide +
						"$Select_Subline$"+ iSubLine + "$Left*ACTIVE SET 0 \0");
			}
			//Show Right on each strap
			if(lowerThird.getRightText() != 0 && lowerThird.getRightText() > 0) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide +
						"$Select_Subline$"+ iSubLine + "$Right*ACTIVE SET 1 \0");
				if(lowerThird.getPosition() != null && lowerThird.getPosition().length > 0) {
					for(int iTitle = 1; iTitle <= lowerThird.getRightText(); iTitle++) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide +
								"$Select_Subline$" + iTitle + "$Right*ACTIVE SET 1 \0");
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide +
								"$Select_Subline$" + iTitle + "$Right*TRANSFORMATION*POSITION*X SET " + 
								lowerThird.getPosition()[0] + " \0");
					}
				}
			} else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThirds$Subline$Side" + WhichSide +
						"$Select_Subline$" + iSubLine + "$Right*ACTIVE SET 0 \0");
			}
		}
	}
	
	public void ChangeOnGraphic(PrintWriter print_writer, String whichGraphic, String Command, int which_side) throws InterruptedException {
		switch (Command.toUpperCase()) {
		case "IN":
			switch (whichGraphic.toUpperCase()) {
			case "FF_HOME_PLAYERPROFILE": case "FF_AWAY_PLAYERPROFILE":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$Change$BG_Logo START\0");
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$Change$BottomHeader START\0");
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$Change$SubHeader START\0");
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$Change$Main$PlayerProfile START\0");
				break;
			case "POINTS_TABLE":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Change$Header START\0");
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Change$Standings START\0");
				break;
			case "FF_SQUAD":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Change$Header START\0");
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Change$Squad START\0");
				break;
			case "FF_TEAM_LINEUP":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$Change$BG_Logo START\0");
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$Change$BottomHeader START\0");
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$Change$SubHeader START\0");
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$Change$Main$Formation START\0");
				break;
			case "L3MATCHID":
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*LTData2In START \0");
				break;
			case "PLAYER_LAST_FIVE_RAID_IN_MATCH":
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Last_5_RaidsChange START \0");
				break;
			case "LT-LEADERBOARD": case "LT_TODAY_TOP_PERFORMER":
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_LeaderBoardChange START \0");
				break;
			case "NAMESUPER_DB": case "NAMESUPER_PLAYER_HOME": case "NAMESUPER_PLAYER_AWAY": case "PLAYER_TACKLE_IN_MATCH":
			case "PLAYER_RAID_IN_MATCH": case "PLAYER_ALL_ROUND_IN_MATCH": case "LT_GRAPHICS": case "STAFF":
			case "NAMESUPER_CARD":	case "THIS_SERIES_STATS_HOME": case "THIS_SERIES_SUPER_RAIDS_TACKLES":
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_LtChange START \0");
				break;
			case "LT-MATCHID": case "LT_MATCH_PROMO": case "LT-SCORELINE":
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LT_IdentChange START \0");
				break;
			case "MINI_POINTS_TABLE": case "MINI_AS_STANDING":
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Mini$Change START \0");
				break;
			}
			
			TimeUnit.MILLISECONDS.sleep(500);
			break;
		case "CHANGE_ON":
			switch (whichGraphic.toUpperCase()) {
			case "FF_HOME_PLAYERPROFILE": case "FF_AWAY_PLAYERPROFILE":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$Change$BG_Logo SHOW 0.0\0");
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$Change$BottomHeader SHOW 0.0\0");
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$Change$SubHeader SHOW 0.0\0");
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$Change$Main$PlayerProfile SHOW 0.0\0");
				break;
			case "POINTS_TABLE":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Change$Header START\0");
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Change$Standings START\0");
				break;
			case "FF_SQUAD":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Change$Header SHOW 0.0\0");
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Change$Squad SHOW 0.0\0");
				break;
			case "FF_TEAM_LINEUP":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$Change$BG_Logo SHOW 0.0\0");
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$Change$BottomHeader SHOW 0.0\0");
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$Change$SubHeader SHOW 0.0\0");
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_FF$Change$Main$Formation SHOW 0.0\0");
				break;
			
			case "L3MATCHID":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*LTDataIn SHOW 2.000 \0");
				break;
			case "PLAYER_LAST_FIVE_RAID_IN_MATCH":
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Last_5_Raids$Essentials SHOW 1.200 \0");
				TimeUnit.MILLISECONDS.sleep(500);
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Last_5_RaidsChange SHOW 0.0 \0");
				break;
			case "LT-LEADERBOARD": case "LT_TODAY_TOP_PERFORMER":
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LeaderBoard$Essentials SHOW 1.200\0");
				TimeUnit.MILLISECONDS.sleep(500);
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_LeaderBoardChange SHOW 0.0 \0");
				break;
			case "NAMESUPER_PLAYER_HOME": case "NAMESUPER_PLAYER_AWAY": case "NAMESUPER_DB": case "PLAYER_TACKLE_IN_MATCH":
			case "PLAYER_RAID_IN_MATCH": case "PLAYER_ALL_ROUND_IN_MATCH": case "LT_GRAPHICS": case "STAFF":
			case "NAMESUPER_CARD":	case "THIS_SERIES_STATS_HOME": case "THIS_SERIES_SUPER_RAIDS_TACKLES":
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Lower_Third$Essentials SHOW 1.200\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Lower_Third$Subline SHOW 1.200\0");
				TimeUnit.MILLISECONDS.sleep(500);
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_LtChange SHOW 0.0 \0");
				break;
			case "LT-MATCHID": case "LT_MATCH_PROMO": case "LT-SCORELINE":
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LT_Ident$Essentials SHOW 1.400 \0");
				TimeUnit.MILLISECONDS.sleep(500);
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LT_IdentChange SHOW 0.0 \0");
				break;
			case "MINI_POINTS_TABLE": case "MINI_AS_STANDING":
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Mini$InOut SHOW 1.100\0");
				TimeUnit.MILLISECONDS.sleep(1000);
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Mini$Change SHOW 0.0 \0");
			}
			break;
		}
	}
	
	public void populateAnimation(PrintWriter print_writer, Match match, String session_selected_broadcaster, String graphic_OnScreen, String whichgraphic, 
			KabaddiService kabaddiService,Configurations config,List<PlayerPreMatchData> pastAndCurrMatchData) throws InterruptedException, JAXBException, 
			NumberFormatException, IOException, SAXException, ParserConfigurationException, FactoryConfigurationError {
		switch (whichgraphic.toUpperCase()) {
		case "FF_HOME_PLAYERPROFILE": case "FF_AWAY_PLAYERPROFILE":
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			TimeUnit.MILLISECONDS.sleep(1000);
			
			populateFFPlayerProfile(print_writer,pastAndCurrMatchData,data.split(",")[0], Integer.valueOf(data.split(",")[1]), 
					data.split(",")[2], data.split(",")[3], match, config, 1, kabaddiService);
			
			TimeUnit.MILLISECONDS.sleep(1000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
		case "POINTS_TABLE":
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			TimeUnit.MILLISECONDS.sleep(1000);
			
			populatePointsTable(print_writer, data.split(",")[0], data.split(",")[1],leagueTable.getLeagueTeams(),match, kabaddiService, which_side);
			
			TimeUnit.MILLISECONDS.sleep(1000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
		case "FF_SQUAD":
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			TimeUnit.MILLISECONDS.sleep(1000);
			
			populateFFSquad(print_writer,data.split(",")[0],Integer.valueOf(data.split(",")[1]), match, config, 1, kabaddiService);
			
			TimeUnit.MILLISECONDS.sleep(1000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
		case "FF_TEAM_LINEUP":
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			TimeUnit.MILLISECONDS.sleep(1000);
			
			populateFFTeamLineUp(print_writer,data.split(",")[0], match, config, 1, kabaddiService);
			
			TimeUnit.MILLISECONDS.sleep(1000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
		case "PLAYER_LAST_FIVE_RAID_IN_MATCH":
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			
			TimeUnit.MILLISECONDS.sleep(1000);
			
			populateLastFiveRaids(print_writer,Integer.valueOf(data.split(",")[1]),data.split(",")[2], kabaddiService.getAllPlayer(), 
					match, session_selected_broadcaster,kabaddiService,config, 1);
			
			TimeUnit.MILLISECONDS.sleep(2000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			
			break;
		case "MINI_POINTS_TABLE":
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			
			TimeUnit.MILLISECONDS.sleep(1800);
			LeagueTable league_table = null;
			if(new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.LEAGUE_TABLE_DIRECTORY + KabaddiUtil.LEAGUETABLE_XML).exists()) {
				league_table = (LeagueTable)JAXBContext.newInstance(LeagueTable.class).createUnmarshaller().unmarshal(
						new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.LEAGUE_TABLE_DIRECTORY + KabaddiUtil.LEAGUETABLE_XML));
			}
			populatePointsTableMini(print_writer, data.split(",")[0],Integer.valueOf(data.split(",")[1]),league_table.getLeagueTeams(),
					match,session_selected_broadcaster,kabaddiService, 1);
			TimeUnit.MILLISECONDS.sleep(2000);

			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
		case "MINI_AS_STANDING":
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			
			TimeUnit.MILLISECONDS.sleep(1800);
			LeagueTable old_league_table = null;
			LeagueTable main_league_table = null;
			
			if(new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.LEAGUE_TABLE_DIRECTORY + KabaddiUtil.LEAGUETABLE_XML).exists()) {
				old_league_table = (LeagueTable)JAXBContext.newInstance(LeagueTable.class).createUnmarshaller().unmarshal(
						new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.LEAGUE_TABLE_DIRECTORY + KabaddiUtil.LEAGUETABLE_XML));
				
				 main_league_table = (LeagueTable)JAXBContext.newInstance(LeagueTable.class).createUnmarshaller().unmarshal(
						new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.LEAGUE_TABLE_DIRECTORY + KabaddiUtil.LEAGUETABLE_XML));
			}
			
			List<LeagueTeam> new_league_table = null;
			new_league_table = KabaddiFunctions.PointsTableAsStanding(main_league_table.getLeagueTeams(), match, KabaddiUtil.UPKL); 
			
			populatePointsTableStanding(print_writer, data.split(",")[0], old_league_table.getLeagueTeams(), new_league_table, match, 
					session_selected_broadcaster, kabaddiService, Integer.valueOf(data.split(",")[1]), 1);
			TimeUnit.MILLISECONDS.sleep(2000);

			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
			
		case "NAMESUPER_DB":
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);

			TimeUnit.MILLISECONDS.sleep(1800);
			lowerThird = new LowerThird("Dehighlight",0,0,0,0,0,0,null);
			
			HideAndShowL3rdSubStrapContainers(print_writer, 1);
			setPositionOfLT(print_writer, "", 1, 0);
			
			for(NameSuper ns : kabaddiService.getNameSupers()) {
				  if(ns.getNamesuperId() == Integer.valueOf(data.split(",")[1])) {
						populateNameSuperDB(print_writer, data.split(",")[0],ns, match, session_selected_broadcaster,1);
				  }
			}
			TimeUnit.MILLISECONDS.sleep(2000);

			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break; 
		case "LT-LEADERBOARD": case "LT_TODAY_TOP_PERFORMER":
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			TimeUnit.MILLISECONDS.sleep(1800);
			
			populateLtLeaderBoard(print_writer,pastAndCurrMatchData,data.split(",")[0],data.split(",")[1], match, 
					kabaddiService, config, 1);
			
			TimeUnit.MILLISECONDS.sleep(2000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
		case "THIS_SERIES_SUPER_RAIDS_TACKLES":
			which_graphics_onscreen = "THIS_SERIES_SUPER_RAIDS_TACKLES";
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			TimeUnit.MILLISECONDS.sleep(1800);
			
			lowerThird = new LowerThird("Dehighlight",1,0,0,3,0,0,null);
			
			HideAndShowL3rdSubStrapContainers(print_writer, 1);
			setPositionOfLT(print_writer, "", 1, 1);
			
			populateThisSeriesStats(print_writer,pastAndCurrMatchData, data.split(",")[0], Integer.valueOf(data.split(",")[1]), data.split(",")[2],
					data.split(",")[3], match, session_selected_broadcaster, kabaddiService, config, "POPULATE-L3-THIS_SERIES_SUPER_RAIDS_TACKLES", 1);
			

			TimeUnit.MILLISECONDS.sleep(2000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
			
		case "THIS_SERIES_STATS_HOME":
			which_graphics_onscreen = "THIS_SERIES_STATS_HOME";
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			TimeUnit.MILLISECONDS.sleep(1800);
			
			lowerThird = new LowerThird("Dehighlight",1,0,0,4,0,0,null);
			
			HideAndShowL3rdSubStrapContainers(print_writer, 1);
			setPositionOfLT(print_writer, "", 1, 1);
			
			populateThisSeriesStats(print_writer,pastAndCurrMatchData, data.split(",")[0], Integer.valueOf(data.split(",")[1]),
					data.split(",")[2],data.split(",")[3], match, session_selected_broadcaster, kabaddiService, config, "POPULATE-L3-THIS_SERIES_HOME", 1);
			

			TimeUnit.MILLISECONDS.sleep(2000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
		case "NAMESUPER_PLAYER_HOME":
			
			which_graphics_onscreen = "NAMESUPER_PLAYER_HOME";
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			TimeUnit.MILLISECONDS.sleep(1800);
			
			lowerThird = new LowerThird("Dehighlight",0,0,0,0,0,0,null);
			
			HideAndShowL3rdSubStrapContainers(print_writer, 1);
			setPositionOfLT(print_writer, "", 1, 0);
			
			populateNameSuperPlayer(print_writer, data.split(",")[0],
					Integer.valueOf(data.split(",")[1]), data.split(",")[2],data.split(",")[3], kabaddiService.getAllPlayer(), match,
					session_selected_broadcaster,kabaddiService,config, 1);
			

			TimeUnit.MILLISECONDS.sleep(2000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
		case "NAMESUPER_PLAYER_AWAY":
			
			which_graphics_onscreen = "NAMESUPER_PLAYER_AWAY";
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			
			TimeUnit.MILLISECONDS.sleep(1800);
			lowerThird = new LowerThird("Dehighlight",0,0,0,0,0,0,null);
			
			HideAndShowL3rdSubStrapContainers(print_writer, 1);
			setPositionOfLT(print_writer, "", 1, 0);
			
			populateNameSuperPlayer(print_writer, data.split(",")[0],
					Integer.valueOf(data.split(",")[1]), data.split(",")[2],data.split(",")[3], kabaddiService.getAllPlayer(), match,
					session_selected_broadcaster,kabaddiService,config, 1);
			

			TimeUnit.MILLISECONDS.sleep(2000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
		case "PLAYER_TACKLE_IN_MATCH":
			which_graphics_onscreen = "PLAYER_TACKLE_IN_MATCH";
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			
			TimeUnit.MILLISECONDS.sleep(1800);
			
			lowerThird = new LowerThird("Dehighlight",1,0,0,3,0,0,null);
			
			HideAndShowL3rdSubStrapContainers(print_writer, 1);
			setPositionOfLT(print_writer, "", 1, 1);
			
			populatePlayerTackle(print_writer, data.split(",")[0],Integer.valueOf(data.split(",")[1]), data.split(",")[2],data.split(",")[3], 
					kabaddiService.getAllPlayer(), match,session_selected_broadcaster,kabaddiService,config, 1);
			
			TimeUnit.MILLISECONDS.sleep(2000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
		case "PLAYER_RAID_IN_MATCH":
			which_graphics_onscreen = "PLAYER_RAID_IN_MATCH";
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			
			TimeUnit.MILLISECONDS.sleep(1800);
			
			lowerThird = new LowerThird("Dehighlight",1,0,0,3,0,0,null);
			
			HideAndShowL3rdSubStrapContainers(print_writer, 1);
			setPositionOfLT(print_writer, "", 1, 1);
			
			populatePlayerRaid(print_writer, data.split(",")[0],Integer.valueOf(data.split(",")[1]),data.split(",")[2],data.split(",")[3], 
					kabaddiService.getAllPlayer(), match,session_selected_broadcaster,kabaddiService,config, 1);
			
			TimeUnit.MILLISECONDS.sleep(2000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;	
		case "PLAYER_ALL_ROUND_IN_MATCH":
			which_graphics_onscreen = "PLAYER_ALL_ROUND_IN_MATCH";
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			
			TimeUnit.MILLISECONDS.sleep(1800);
			
			lowerThird = new LowerThird("Dehighlight",1,0,0,4,0,0,null);
			
			HideAndShowL3rdSubStrapContainers(print_writer, 1);
			setPositionOfLT(print_writer, "", 1, 1);
			
			populatePlayerAllRound(print_writer, data.split(",")[0],Integer.valueOf(data.split(",")[1]), data.split(",")[2],data.split(",")[3], 
					kabaddiService.getAllPlayer(), match,session_selected_broadcaster,kabaddiService,config, 1);
			
			TimeUnit.MILLISECONDS.sleep(2000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
		case "LT-MATCHID":
			which_graphics_onscreen = "LT-MATCHID";
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			
			setPositionOfLT(print_writer, "", 1, 1);
			
			populateLtMatchId(print_writer,data.split(",")[0], match, session_selected_broadcaster,
					kabaddiService.getVariousTexts(),1);
			
			TimeUnit.MILLISECONDS.sleep(2000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
		case "LT_MATCH_PROMO":
			which_graphics_onscreen = "LT_MATCH_PROMO";
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			
			setPositionOfLT(print_writer, "", 1, 1);
			
			for(Fixture fix : KabaddiFunctions.processAllFixtures(kabaddiService)) {
				if(fix.getMatchnumber() == Integer.valueOf(data.split(",")[1])) {
					populateLTMatchPromo(print_writer, data.split(",")[0],data.split(",")[2], fix, match, session_selected_broadcaster, 
							kabaddiService.getGrounds(),1);
				}
			}
			
			TimeUnit.MILLISECONDS.sleep(2000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
		case "LT-SCORELINE":
			which_graphics_onscreen = "LT-SCORELINE";
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			
			setPositionOfLT(print_writer, "", 1, 1);
			
			populateLtScoreLine(print_writer,data.split(",")[0], match, session_selected_broadcaster,
					kabaddiService.getVariousTexts(),1);
			
			TimeUnit.MILLISECONDS.sleep(2000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
		case "NAMESUPER_CARD":
			which_graphics_onscreen = "NAMESUPER_CARD";
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			
			TimeUnit.MILLISECONDS.sleep(1800);
			
			lowerThird = new LowerThird("Dehighlight",0,0,0,0,0,0,null);
			
			HideAndShowL3rdSubStrapContainers(print_writer, 1);
			setPositionOfLT(print_writer, "", 1, 0);
			
			populateNameSuperCard(print_writer, Integer.valueOf(data.split(",")[1]), data.split(",")[2], Integer.valueOf(data.split(",")[3]),
					data.split(",")[4], match, session_selected_broadcaster,kabaddiService,1,config);
			
			TimeUnit.MILLISECONDS.sleep(2000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
		case "STAFF":
			which_graphics_onscreen = "STAFF";
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			
			TimeUnit.MILLISECONDS.sleep(1800);
			
			lowerThird = new LowerThird("Dehighlight",0,0,0,0,0,0,null);
			
			HideAndShowL3rdSubStrapContainers(print_writer, 1);
			setPositionOfLT(print_writer, "", 1, 0);
			
			for(Staff st : kabaddiService.getStaffs()) {
				  if(st.getStaffId() == Integer.valueOf(data.split(",")[1])) {
					  populateStaff(print_writer, data.split(",")[2], st,kabaddiService.getTeams(), match, 
							  session_selected_broadcaster,kabaddiService,1,config);
				  }
			}
			
			TimeUnit.MILLISECONDS.sleep(2000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
		case "LT_GRAPHICS":	
			which_graphics_onscreen = "LT_GRAPHICS";
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			
			TimeUnit.MILLISECONDS.sleep(1800);
			
			Map<String, Object> rowData =  KabaddiFunctions.ReadExcel(KabaddiUtil.LT_EXCEL).get(data);
			
			int cols = rowData.get("COLS") != null ? (rowData.get("COLS") instanceof Number ? ((Number) rowData.get("COLS")).intValue() : Integer.parseInt(rowData.get("COLS").toString().trim())) : 0;
	        int rows = rowData.get("ROWS") != null ? (rowData.get("ROWS") instanceof Number ? ((Number) rowData.get("ROWS")).intValue() : Integer.parseInt(rowData.get("ROWS").toString().trim())) : 0;
	       
	        String[] pos = new String[cols];
	        
	        if(cols == 2) {
	        	pos[0] = String.valueOf(102);
	        	pos[1] = String.valueOf(248);
	        }else if(cols == 3) {
	        	pos[0] = String.valueOf(25);
	        	pos[1] = String.valueOf(165);
	        	pos[2] = String.valueOf(308);
	        }else if(cols == 4) {
	        	pos[0] = String.valueOf(25);
	        	pos[1] = String.valueOf(117);
	        	pos[2] = String.valueOf(226);
	        	pos[3] = String.valueOf(326);
	        }else if(cols == 5) {
	        	pos[0] = String.valueOf(25);
	        	pos[1] = String.valueOf(104);
	        	pos[2] = String.valueOf(194);
	        	pos[3] = String.valueOf(266);
	        	pos[4] = String.valueOf(340);
	        }
	        
			if(rows == 1) {
				lowerThird = new LowerThird("Dehighlight",rows,0,0,cols,0,0,null);
			}else {
				lowerThird = new LowerThird("Dehighlight",rows,cols,cols,0,0,0,pos);
			}
			
			HideAndShowL3rdSubStrapContainers(print_writer, 1);
			setPositionOfLT(print_writer, "", 1, rows);
			
			populateLT(data,print_writer,config,1);

			TimeUnit.MILLISECONDS.sleep(2000);
			
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
		}
	}
	
	public void processL3Preview(String whichgraphic, PrintWriter print_writer, int whichside, Configurations config,Match match)
	{
		String previewCommands = "";
		System.out.println(whichside +" : "+which_graphics_onscreen);
		switch (config.getBroadcaster().toUpperCase()) {
		case KabaddiUtil.UPKL:
			if(whichside == 1) {
				switch(whichgraphic.toUpperCase()) {
				case "NAMESUPER_DB": case "NAMESUPER_PLAYER_HOME": case "NAMESUPER_PLAYER_AWAY": case "STAFF": case "NAMESUPER-CARD":
				case "PLAYER_TACKLE_IN_MATCH": case "PLAYER_RAID_IN_MATCH": case "PLAYER_ALL_ROUND_IN_MATCH": case "LT_GRAPHICS": 
				case "THIS_SERIES_STATS_HOME": case "THIS_SERIES_SUPER_RAIDS_TACKLES":
					previewCommands = "anim_Infobar$Push 1.000 anim_Lower_Third$Essentials 1.200 anim_Lower_Third$Essentials$In 1.200 "
							+ "anim_Lower_Third$Subline 1.200 anim_Lower_Third$Subline$In 1.020";
					break;
				case "SUB":
					previewCommands = "anim_Infobar$Push 1.000 anim_Substitute$Essentials 1.200 anim_Substitute$Essentials$In 1.200 "
							+ "anim_Substitute$Subline 1.200 anim_Substitute$Subline$In 1.020";
					break;
				case "LT-MATCHID": case "LT_MATCH_PROMO": case "LT-SCORELINE":
					previewCommands = "anim_Infobar$Push 1.000 anim_LT_Ident 1.200 anim_LT_Ident$In 1.200";
					break;
				case "LT-LEADERBOARD": case "LT_TODAY_TOP_PERFORMER":
					previewCommands = "anim_Infobar$Push 1.000 anim_LeaderBoard$Essentials 1.200 anim_LeaderBoard$Essentials$In 1.200";
					break;
				case "PLAYER_LAST_FIVE_RAID_IN_MATCH":
					previewCommands = "anim_Infobar$Push 1.000 anim_Last_5_Raids 1.200 anim_Last_5_Raids$Essentials 1.200 anim_Last_5_Raids$Essentials$In 1.200";
					break;
				case "SUPER_POINT":
					previewCommands = "anim_Infobar$Push 1.000 anim_Lt_SuperPoints$Essentials 1.200 anim_Lt_SuperPoints$Essentials$In 1.200";
					break;
				case "MINI_POINTS_TABLE": case "MINI_AS_STANDING":
					previewCommands = "Anim_Mini$InOut 1.100 Anim_Mini$InOut$Essentials 1.100 Anim_Mini$InOut$Essentials$In 1.000 "
							+ "Anim_Mini$InOut$Data 1.100 Anim_Mini$InOut$Data$In 0.840";
					break;
				}
			}else if(whichside == 2){
				switch (whichgraphic.toUpperCase()) {
				case "NAMESUPER_DB": case "NAMESUPER_PLAYER_HOME": case "NAMESUPER_PLAYER_AWAY": case "PLAYER_TACKLE_IN_MATCH": 
				case "PLAYER_RAID_IN_MATCH": case "PLAYER_ALL_ROUND_IN_MATCH": case "LT_GRAPHICS": case "THIS_SERIES_STATS_HOME":
				case "STAFF": case "NAMESUPER-CARD": case "THIS_SERIES_SUPER_RAIDS_TACKLES":
					previewCommands =  "Anim_LtChange 0.700 Anim_LtChange$Image 0.700 Anim_LtChange$Badge 0.700 Anim_LtChange$Header 0.700 "
							+ "Anim_LtChange$Info 0.700 Anim_LtChange$Sublines 0.700 Anim_LtChange$Lt_Position 0.700";
					break;
				case "LT-MATCHID": case "LT_MATCH_PROMO": case "LT-SCORELINE":
					previewCommands = "anim_LT_IdentChange 0.700";
					break;
				case "LT-LEADERBOARD": case "LT_TODAY_TOP_PERFORMER":
					previewCommands = "anim_LeaderBoardChange 1.200";
					break;	
				case "PLAYER_LAST_FIVE_RAID_IN_MATCH":
					previewCommands = "Anim_Last_5_RaidsChange 0.700";
					break;
				case "MINI_POINTS_TABLE": case "MINI_AS_STANDING":
					previewCommands = "Anim_Mini$Change 0.840 Anim_Mini$Change$Change_In 0.840 Anim_Mini$Change$Change_Out 0.600";
					break;
				}
			}
			
			print_writer.println("-1 RENDERER PREVIEW SCENE*/Default/Overlays C:/Temp/Preview.tga " + previewCommands + "\0");
			
			break;
		}
	}
	public void processFFPreview(String whichgraphic, PrintWriter print_writer, int whichside, Configurations config,Match match)
	{
		String previewCommands = "";
		switch (config.getBroadcaster().toUpperCase()) {
		case KabaddiUtil.UPKL:
			if(whichside == 1) {
				switch(whichgraphic.toUpperCase()) {
				case "FF_MATCHID": case "FF_SCORELINE": case "FF_MATCH_PROMO": case "FF_MATCHSTATS": case "FF_TEAMS": case "LEADERBOARD": case "TODAY_TOP_PERFORMER":
				case "FF_DOUBLE_TEAMS": case "FF_SUBSTITUTES": case "FF_SQUAD": case "FF_TEAM_LINEUP": case "FF_HOME_PLAYERPROFILE": case "FF_AWAY_PLAYERPROFILE":
				case "POINTS_TABLE":	
					
					previewCommands = "Anim_FF 1.700 anim_Infobar$Push 0.500 Anim_FF$In_Out 1.700 Anim_FF$In_Out$Essentials 1.700 "
							+ "Anim_FF$In_Out$Essentials$In 0.860 Anim_FF$In_Out$BG_Logo 1.700 Anim_FF$In_Out$BG_Logo$In_Out 1.700 "
							+ "Anim_FF$In_Out$BG_Logo$In_Out$In 0.460 Anim_FF$In_Out$BottomHeader 1.700 Anim_FF$In_Out$BottomHeader$In_out 1.700 "
							+ "Anim_FF$In_Out$BottomHeader$In_out$In 1.660 Anim_FF$In_Out$SubHeader 1.700 "
							+ "Anim_FF$In_Out$SubHeader$In 1.660 ";
					
					switch(whichgraphic.toUpperCase()) {
					case "FF_MATCHID": case "FF_SCORELINE": case "FF_MATCH_PROMO":
						previewCommands = previewCommands + "Anim_FF$In_Out$Main$In_Out 1.700 Anim_FF$In_Out$Main$In_Out$MatchID 1.700 Anim_FF$In_Out$Main$In_Out$MatchID$In 1.400";
						break;
					case "FF_MATCHSTATS":
						previewCommands = previewCommands + "Anim_FF$In_Out$Main$In_Out 1.700 Anim_FF$In_Out$Main$In_Out$GlobalStats 1.700 Anim_FF$In_Out$Main$In_Out$GlobalStats$In 1.420";
						break;
					case "FF_TEAMS":
						previewCommands = previewCommands + "Anim_FF$In_Out$Main$In_Out 1.700 Anim_FF$In_Out$Main$In_Out$Teams 1.700 Anim_FF$In_Out$Main$In_Out$Teams$In 1.540";
						break;
					case "LEADERBOARD": case "TODAY_TOP_PERFORMER":
						previewCommands = previewCommands + "Anim_FF$In_Out$Main$In_Out 1.700 Anim_FF$In_Out$Main$In_Out$Leaderboard 1.700 Anim_FF$In_Out$Main$In_Out$Leaderboard$In 1.500";
						break;
					case "FF_DOUBLE_TEAMS": 
						previewCommands = previewCommands + "Anim_FF$In_Out$Main$In_Out 1.700 Anim_FF$In_Out$Main$In_Out$Playing7 1.700 Anim_FF$In_Out$Main$In_Out$Playing7$In 1.500";
						break;
					case "FF_SUBSTITUTES": case "FF_SQUAD":
						previewCommands = previewCommands + "Anim_FF$In_Out$Main$In_Out 1.700 Anim_FF$In_Out$Main$In_Out$Squad_Individual 1.700 Anim_FF$In_Out$Main$In_Out$Squad_Individual$In 1.540";
						break;
					case "FF_HOME_PLAYERPROFILE": case "FF_AWAY_PLAYERPROFILE":
						previewCommands = previewCommands + "Anim_FF$In_Out$Main$In_Out 1.700 Anim_FF$In_Out$Main$In_Out$PlayerProfile 1.700 "
								+ "Anim_FF$In_Out$Main$In_Out$PlayerProfile$In 1.500";
						break;
					case "FF_TEAM_LINEUP":
						previewCommands = previewCommands + "Anim_FF$In_Out$Main$In_Out 1.700 Anim_FF$In_Out$Main$In_Out$Formation 1.700 "
								+ "Anim_FF$In_Out$Main$In_Out$Formation$In 1.500";
						break;
					case "POINTS_TABLE":
						previewCommands = previewCommands + "Anim_FF$In_Out$Main$In_Out 1.700 Anim_FF$In_Out$Main$In_Out$Standings 1.700 Anim_FF$In_Out$Main$In_Out$Standings$In 1.700";
						
						break;	
					}
					break;
				
				
				}
			}else if(whichside == 2){
				switch (whichgraphic.toUpperCase()) {
				case "FF_HOME_PLAYERPROFILE": case "FF_AWAY_PLAYERPROFILE":
					previewCommands = "Anim_FF 1.700 Anim_FF$Change 2.180 "
							+ "Anim_FF$Change$BG_Logo 0.880 Anim_FF$Change$BG_Logo$Change_Out 0.500 "
							+ "Anim_FF$Change$BG_Logo$Change_In 0.880 Anim_FF$Change$BottomHeader 1.660 Anim_FF$Change$BottomHeader$Change_Out 0.440 "
							+ "Anim_FF$Change$BottomHeader$Change_In 1.660 Anim_FF$Change$SubHeader 1.660 Anim_FF$Change$SubHeader$Change_Out 0.437 "
							+ "Anim_FF$Change$SubHeader$Change_In 1.660 Anim_FF$Change$Main$PlayerProfile 1.960 Anim_FF$Change$Main$PlayerProfile$Change_In 1.960 "
							+ "Anim_FF$Change$Main$PlayerProfile$Change_Out 0.655";
					break;
				case "POINTS_TABLE":
					previewCommands = "anim_Fullframes 2.793 anim_Fullframes$In_Out 1.800 anim_Fullframes$In_Out$Essentials 1.800 anim_Fullframes$In_Out$Essentials$In 1.200 "
							+ "Change$Header 0.900 Change$Header$Change_Out 0.500 Change$Header$Change_In 0.900 Change$Standings 1.300 Change$Standings$Change_Out 0.500 "
							+ "Change$Standings$Change_In 1.300";
					break;
				case "FF_SQUAD":
					previewCommands = "anim_Fullframes 2.793 anim_Fullframes$In_Out 1.800 anim_Fullframes$In_Out$Essentials 1.800 anim_Fullframes$In_Out$Essentials$In 1.200 "
							+ "Change$Header 0.900 Change$Header$Change_Out 0.500 Change$Header$Change_In 0.900 Change$Squad 1.300 Change$Squad$Change_Out 0.500 "
							+ "Change$Squad$Change_In 1.300";
					break;
				case "FF_TEAM_LINEUP":
					previewCommands = "Anim_FF 1.700 Anim_FF$Change 2.180 "
							+ "Anim_FF$Change$BG_Logo 0.880 Anim_FF$Change$BG_Logo$Change_Out 0.500 "
							+ "Anim_FF$Change$BG_Logo$Change_In 0.880 Anim_FF$Change$BottomHeader 1.660 Anim_FF$Change$BottomHeader$Change_Out 0.440 "
							+ "Anim_FF$Change$BottomHeader$Change_In 1.660 Anim_FF$Change$SubHeader 1.660 Anim_FF$Change$SubHeader$Change_Out 0.437 "
							+ "Anim_FF$Change$SubHeader$Change_In 1.660 Anim_FF$Change$Main$Formation 1.960 Anim_FF$Change$Main$Formation$Change_In 1.960 "
							+ "Anim_FF$Change$Main$Formation$Change_Out 0.655";
					break;
				}
			}
			
			print_writer.println("-1 RENDERER PREVIEW SCENE*/Default/FullFrames C:/Temp/Preview.tga " + previewCommands + "\0");
			
			break;
		}
	}
}
