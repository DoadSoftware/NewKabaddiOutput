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

public class GIPKL extends Scene {

	public String session_selected_broadcaster = KabaddiUtil.GIPKL;

	public ScoreBug scorebug = new ScoreBug();
	public LowerThird lowerThird;
	public String which_graphics_onscreen = "";
	public String photo_path = "C:\\\\Images\\\\GIPKL\\\\Photos\\\\";
	private String local_photo_path = "\\\\c\\\\Images\\\\GIPKL\\\\Photos\\\\";
	public String excel_photo_path = "C:\\\\Images\\\\GIPKL\\\\KPI\\\\";
	private String local_excel_photo_path = "\\\\c\\\\Images\\\\GIPKL\\\\KPI\\\\";
	public String logo_path = "IMAGE*/Default/Essentials/Badge/";
	public String logo_bw_path = "IMAGE*/Default/Essentials/Badge_BW/";
	public String base_path = "IMAGE*/Default/Essentials/Base/";
	public String text_path = "IMAGE*/Default/Essentials/Text/";
	private String status = "";
	public int which_side = 0,Lt_FF_WhichSide = 1;
	public String data = "",containerName = "",value = "";
	public boolean doOrDieOnScreen = false, superDirectorOnScreen = false;
	public ObjectMapper objectMapper = new ObjectMapper(); 
	public LeagueTable leagueTable = null;
	public List<PlayerPreMatchData> pastAndCurrMatchDataList = null;
	public List<Player> Playing_Seven,otherSquad;
	public Team LineUp_Team;
	public Match mtch=new Match();
	
	public GIPKL() {
		super();
	}
	
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}

	public ScoreBug updateScoreBug(List<Scene> scenes,KabaddiService kabaddiService, Match match, Match swapMatch, PrintWriter print_writer)throws InterruptedException, 
		MalformedURLException, IOException, SAXException {
		if (scorebug.isScorebug_on_screen() == true) {
			scorebug = populateScoreBug(true, scorebug, print_writer, scenes.get(0).getScene_path(),2, swapMatch,session_selected_broadcaster);
		}
		return scorebug;
	}
	
	public Object ProcessGraphicOption(String whatToProcess,List<PlayerPreMatchData> pastAndCurrMatchData, Match match, Match swapMatch, Api_pre_match api_pre_match, KabaddiService kabaddiService, PrintWriter print_writer, 
			List<Scene> scenes, String valueToProcess,Configurations config)throws InterruptedException, NumberFormatException, MalformedURLException, IOException, JAXBException, 
			SAXException {
		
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
		case "FF_FULL_PLAYER_SQUAD_GRAPHIC_OPTIONS":
			return objectMapper.writeValueAsString(kabaddiService.getTeams()).toString();
			
		//scorebug
		case "POPULATE-INFOBAR-IDENT": case "POPULATE-INFOBAR-IDENT_DATA": case "POPULATE-SCOREBUG": case "POPULATE-RAIDER": case "POPULATE-RAIDER_STATS": 
		case "POPULATE-INFOBAR-H2H": case "POPULATE-INFOBAR-PB": case "POPULATE-INFOBAR-FREETEXT": case "POPULATE-HOME_NEXT_REVIVAL": case "POPULATE-AWAY_NEXT_REVIVAL":
		case "POPULATE-INFOBAR-HOME_TIME_OUT": case "POPULATE-INFOBAR-AWAY_TIME_OUT": case "POPULATE-INFOBAR-HOME_DEFENDER": case "POPULATE-INFOBAR-AWAY_DEFENDER":
		
		//FF
		case "POPULATE-FF-MATCHID": case "POPULATE-FF-SCORELINE": case "POPULATE-FF_MATCH_PROMO": case "POPULATE-FF-MATCHSTATS": 
		case "POPULATE-FF-TEAMS": case "POPULATE-FF_HOME_PLAYERPROFILE": case "POPULATE-FF_AWAY_PLAYERPROFILE": 
		case "POPULATE-FF_TEAM_LINEUP": case "POPULATE-LEADERBOARD": case "POPULATE-FF-DOUBLE_TEAMS": case "POPULATE-FF_SQUAD":
		case "POPULATE-FF-POINTS_TABLE": case "POPULATE-FF-SUBSTITUTES": case "POPULATE-TODAY_TOP_PERFORMER": case "POPULATE-FF-ORDER_OF_PLAY":
		case "POPULATE-FF_FULL_PLAYER_SQUAD": case "POPULATE-FF_TACTICAL": case "POPULATE-PLAYOFFTREE":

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
				scenes.get(0).scene_load(print_writer, session_selected_broadcaster);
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
			case "POPULATE-FF-POINTS_TABLE": case "POPULATE-FF-SUBSTITUTES": case "POPULATE-TODAY_TOP_PERFORMER": case "POPULATE-FF-ORDER_OF_PLAY":
			case "POPULATE-FF_FULL_PLAYER_SQUAD": case "POPULATE-PLAYOFFTREE":
//				scenes.get(1).scene_load(print_writer, session_selected_broadcaster);
//				if(!which_graphics_onscreen.equalsIgnoreCase("SCOREBUG") && !which_graphics_onscreen.equalsIgnoreCase("IDENT")) {
//					this.status = "FF";
//					scenes.get(1).scene_load(print_writer, session_selected_broadcaster);
//				}else {
//					this.status = "SCOREBUG";
//				}
				break;
			default:
				if(which_graphics_onscreen.isEmpty()) {
					scenes.get(2).setScene_path(valueToProcess.split(",")[0]);
					scenes.get(2).scene_load(print_writer, session_selected_broadcaster);
				}
				break;
			}
			System.out.println(whatToProcess);
			switch (whatToProcess.toUpperCase()) {
			case "POPULATE-MINI-POINTS_TABLE":
				LeagueTable league_table = null;
				String whichCatogary = "";
				if(valueToProcess.split(",")[2].equalsIgnoreCase("men")) {
					whichCatogary = "LeagueTableMen.xml";
				}else if(valueToProcess.split(",")[2].equalsIgnoreCase("women")) {
					whichCatogary = "LeagueTableWomen.xml";
				}
				
				if(new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.LEAGUE_TABLE_DIRECTORY + whichCatogary).exists()) {
					league_table = (LeagueTable)JAXBContext.newInstance(LeagueTable.class).createUnmarshaller().unmarshal(
							new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.LEAGUE_TABLE_DIRECTORY + whichCatogary));
				}
				
				setPositionOfLT(print_writer, whatToProcess, Lt_FF_WhichSide, 1);
				
				populatePointsTableMini(print_writer, valueToProcess.split(",")[0], valueToProcess.split(",")[1], valueToProcess.split(",")[2],
						league_table.getLeagueTeams(), kabaddiService.getTeams(), match,session_selected_broadcaster);
				
				processL3Preview("MINI_POINTS_TABLE", print_writer, 1, config, match);
				break;
			case "POPULATE-MINI-AS_STANDING":
				LeagueTable old_league_table = null;
				LeagueTable main_league_table = null;
				
				String whichMenOrWomen= "";
				if(valueToProcess.split(",")[1].equalsIgnoreCase("men")) {
					whichMenOrWomen = "LeagueTableMen.xml";
				}else if(valueToProcess.split(",")[1].equalsIgnoreCase("women")) {
					whichMenOrWomen = "LeagueTableWomen.xml";
				}
				
				if(new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.LEAGUE_TABLE_DIRECTORY + whichMenOrWomen).exists()) {
					old_league_table = (LeagueTable)JAXBContext.newInstance(LeagueTable.class).createUnmarshaller().unmarshal(
							new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.LEAGUE_TABLE_DIRECTORY + whichMenOrWomen));
					
					 main_league_table = (LeagueTable)JAXBContext.newInstance(LeagueTable.class).createUnmarshaller().unmarshal(
							new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.LEAGUE_TABLE_DIRECTORY + whichMenOrWomen));
				}
				
				List<LeagueTeam> new_league_table = null;
				new_league_table = KabaddiFunctions.PointsTableAsStanding(main_league_table.getLeagueTeams(), match, KabaddiUtil.GIPKL); 
				
				setPositionOfLT(print_writer, whatToProcess, Lt_FF_WhichSide, 1);
				
				populatePointsTableStanding(print_writer, valueToProcess.split(",")[0], valueToProcess.split(",")[1], old_league_table.getLeagueTeams(), 
						new_league_table, kabaddiService.getTeams(), match, session_selected_broadcaster);
				
				processL3Preview("MINI_AS_STANDING", print_writer, 1, config, match);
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
				
				lowerThird = new LowerThird("Dehighlight",0,0,0,0,0,0,null);
				
				//HideAndShowL3rdSubStrapContainers(print_writer, Lt_FF_WhichSide);
				setPositionOfLT(print_writer, whatToProcess, Lt_FF_WhichSide, 0);
				
				populateSub(print_writer, Integer.valueOf(valueToProcess.split(",")[1]), Integer.valueOf(valueToProcess.split(",")[2]), 
						match, session_selected_broadcaster,kabaddiService,Lt_FF_WhichSide,config);
				
				processL3Preview("STAFF", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-L3-STAFF":
				data = valueToProcess;
				
				lowerThird = new LowerThird("Dehighlight",0,0,0,0,0,0,null);
				
				HideAndShowL3rdSubStrapContainers(print_writer, Lt_FF_WhichSide);
				setPositionOfLT(print_writer, whatToProcess, Lt_FF_WhichSide, 0);
				
				for(Staff st : kabaddiService.getStaffs()) {
					  if(st.getStaffId() == Integer.valueOf(valueToProcess.split(",")[1])) {
						  populateStaff(print_writer, valueToProcess.split(",")[2], st,kabaddiService.getTeams(), match, 
								  session_selected_broadcaster,kabaddiService,Lt_FF_WhichSide,config);
					  }
				}
				processL3Preview("STAFF", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-L3-NAMESUPER-CARD":
				data = valueToProcess;
				
				lowerThird = new LowerThird("Dehighlight",0,0,0,0,0,0,null);
				
				HideAndShowL3rdSubStrapContainers(print_writer, Lt_FF_WhichSide);
				setPositionOfLT(print_writer, whatToProcess, Lt_FF_WhichSide, 0);
				
//				TimeUnit.MILLISECONDS.sleep(1000);
				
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
		        	pos[1] = String.valueOf(97);
		        	pos[2] = String.valueOf(177);
		        	pos[3] = String.valueOf(249);
		        	pos[4] = String.valueOf(311);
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
				
//				TimeUnit.MILLISECONDS.sleep(1000);
				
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
				
//				TimeUnit.MILLISECONDS.sleep(1000);
				
				populateNameSuperPlayer(print_writer, valueToProcess.split(",")[0],
						Integer.valueOf(valueToProcess.split(",")[1]), valueToProcess.split(",")[2],valueToProcess.split(",")[3], kabaddiService.getAllPlayer(), match,
						session_selected_broadcaster,kabaddiService,config, Lt_FF_WhichSide);
				
				if(whatToProcess.toUpperCase().equalsIgnoreCase("POPULATE-L3-NAMESUPER_PLAYER_HOME")) {
					processL3Preview("NAMESUPER_PLAYER_HOME", print_writer, Lt_FF_WhichSide, config, match);
				}else if(whatToProcess.toUpperCase().equalsIgnoreCase("POPULATE-L3-NAMESUPER_PLAYER_AWAY")) {
					processL3Preview("NAMESUPER_PLAYER_AWAY", print_writer, Lt_FF_WhichSide, config, match);
				}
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
				
				populateSuperPoint(print_writer, valueToProcess.split(",")[0],
						Integer.valueOf(valueToProcess.split(",")[1]), valueToProcess.split(",")[2],valueToProcess.split(",")[3], match,
						session_selected_broadcaster,kabaddiService,config, Lt_FF_WhichSide);
				
				processL3Preview("POPULATE-L3-SUPER_POINT", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-L3-PLAYER_TACKLE_IN_MATCH":
				data = valueToProcess;
				
				lowerThird = new LowerThird("Dehighlight",1,0,0,3,0,0,null);
				
				HideAndShowL3rdSubStrapContainers(print_writer, Lt_FF_WhichSide);
				setPositionOfLT(print_writer, whatToProcess, Lt_FF_WhichSide, 1);
				
//				TimeUnit.MILLISECONDS.sleep(1000);
				
				populatePlayerTackle(print_writer, valueToProcess.split(",")[0],
						Integer.valueOf(valueToProcess.split(",")[1]), valueToProcess.split(",")[2],valueToProcess.split(",")[3], kabaddiService.getAllPlayer(), match,
						session_selected_broadcaster,kabaddiService,config, Lt_FF_WhichSide);
				
				processL3Preview("PLAYER_TACKLE_IN_MATCH", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-L3-PLAYER_RAID_IN_MATCH":
				data = valueToProcess;
				
				lowerThird = new LowerThird("Dehighlight",1,0,0,3,0,0,null);
				
				HideAndShowL3rdSubStrapContainers(print_writer, Lt_FF_WhichSide);
				setPositionOfLT(print_writer, whatToProcess, Lt_FF_WhichSide, 1);
				
//				TimeUnit.MILLISECONDS.sleep(1000);
				
				populatePlayerRaid(print_writer, valueToProcess.split(",")[0],
						Integer.valueOf(valueToProcess.split(",")[1]), valueToProcess.split(",")[2],valueToProcess.split(",")[3], kabaddiService.getAllPlayer(), match,
						session_selected_broadcaster,kabaddiService,config, Lt_FF_WhichSide);
				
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
				
				populateLtScoreLine(print_writer,valueToProcess.split(",")[0], match, session_selected_broadcaster,
						kabaddiService.getVariousTexts(),Lt_FF_WhichSide);
				
				processL3Preview("LT-SCORELINE", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-LT-MATCHID":
				data = valueToProcess;
				
				setPositionOfLT(print_writer, whatToProcess, Lt_FF_WhichSide, 1);
				
				populateLtMatchId(print_writer,valueToProcess.split(",")[0], match, session_selected_broadcaster,
						kabaddiService.getVariousTexts(),Lt_FF_WhichSide);
				
				processL3Preview("LT-MATCHID", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-LT_MATCH_PROMO":
				data = valueToProcess;
				
				setPositionOfLT(print_writer, whatToProcess, Lt_FF_WhichSide, 1);
				
				for(Fixture fix : KabaddiFunctions.processAllFixtures(kabaddiService)) {
					if(fix.getMatchnumber() == Integer.valueOf(valueToProcess.split(",")[1])) {
						populateLTMatchPromo(print_writer, valueToProcess.split(",")[0],valueToProcess.split(",")[2], fix, match, session_selected_broadcaster, 
								kabaddiService.getGrounds(),Lt_FF_WhichSide);
					}
				}
				
				processL3Preview("LT_MATCH_PROMO", print_writer, Lt_FF_WhichSide, config, match);
				break;	
			case "POPULATE-RAIDER_STATS":
				processScoreBugPreview(whatToProcess, print_writer, 1, config);
				break;
			case "POPULATE-RAIDER":
				synchronized (this) {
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
					
				}
				break;
				
			case "POPULATE-INFOBAR-HOME_TIME_OUT":
				if(scorebug.isScorebug_on_screen() == true) {
					if(scorebug.isValue_is_swap() == false) {
						if(scorebug.isScorebug_home_time_out_on_screen() == false) {
							scorebug.setTime_out_player(Integer.valueOf(valueToProcess.split(",")[0]));
							populateScoreBugHomeTimeOut(false, scorebug, print_writer, swapMatch, kabaddiService,session_selected_broadcaster);
						}
					}else {
						if(scorebug.isScorebug_away_time_out_on_screen() == false) {
							scorebug.setTime_out_player(Integer.valueOf(valueToProcess.split(",")[0]));
							populateScoreBugAwayTimeOut(false, scorebug, print_writer, swapMatch, kabaddiService,session_selected_broadcaster);
						}
					}
				}
				processScoreBugPreview(whatToProcess, print_writer, 1, config);
				break;
				
			case "POPULATE-INFOBAR-AWAY_TIME_OUT":
				if(scorebug.isScorebug_on_screen() == true) {
					if(scorebug.isValue_is_swap() == false) {
						if(scorebug.isScorebug_away_time_out_on_screen() == false) {
							scorebug.setTime_out_player(Integer.valueOf(valueToProcess.split(",")[0]));
							populateScoreBugAwayTimeOut(false, scorebug, print_writer, swapMatch, kabaddiService,session_selected_broadcaster);
						}
					}else {
						if(scorebug.isScorebug_home_time_out_on_screen() == false) {
							scorebug.setTime_out_player(Integer.valueOf(valueToProcess.split(",")[0]));
							populateScoreBugHomeTimeOut(false, scorebug, print_writer, swapMatch, kabaddiService,session_selected_broadcaster);
						}
					}
				}
				processScoreBugPreview(whatToProcess, print_writer, 1, config);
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
				if(scorebug.getScorebug_last_h2h() != null && !scorebug.getScorebug_last_h2h().isEmpty()) {
					which_side = 2;
				}else {
					which_side = 1;
				}
				
				scorebug.setScorebug_h2h(valueToProcess.split(",")[0].toUpperCase());
				populateScoreBugH2H(false, scorebug, print_writer, which_side, swapMatch,session_selected_broadcaster);
				processScoreBugPreview(whatToProcess, print_writer, which_side, config);
				break;
				
			case "POPULATE-INFOBAR-HOME_DEFENDER": case "POPULATE-INFOBAR-AWAY_DEFENDER":
				if(Integer.valueOf(valueToProcess.split(",")[1]) == swapMatch.getHomeTeamId()) {
					scorebug.setScorebug_Defender(KabaddiUtil.HOME);
				}else if(Integer.valueOf(valueToProcess.split(",")[1]) == swapMatch.getAwayTeamId()) {
					scorebug.setScorebug_Defender(KabaddiUtil.AWAY);
				}
				
				populateScoreBugDefender(false, scorebug, print_writer, Integer.valueOf(valueToProcess.split(",")[0]), 1, swapMatch, 
						kabaddiService, session_selected_broadcaster);
				processScoreBugPreview(whatToProcess, print_writer, 1, config);
				break;
				
			case "POPULATE-INFOBAR-PB":
				if(Integer.valueOf(valueToProcess.split(",")[0]) == swapMatch.getHomeTeamId()) {
					scorebug.setScorebug_PointBreak(KabaddiUtil.HOME);
				}else if(Integer.valueOf(valueToProcess.split(",")[0]) == swapMatch.getAwayTeamId()) {
					scorebug.setScorebug_PointBreak(KabaddiUtil.AWAY);
				}
				populateScoreBugPointBreak(false, scorebug, print_writer, 1, swapMatch,session_selected_broadcaster);
				processScoreBugPreview(whatToProcess, print_writer, 1, config);
				break;
			case "POPULATE-INFOBAR-FREETEXT":
				if(scorebug.getScorebug_last_freetext() != null && !scorebug.getScorebug_last_freetext().isEmpty()) {
					which_side = 2;
				}else {
					which_side = 1;
				}
				scorebug.setScorebug_freetext(valueToProcess.split(",")[0]);
				populateScoreBugFreeText(false, scorebug, print_writer, 1, kabaddiService.getInfobarStats(), session_selected_broadcaster);
				processScoreBugPreview(whatToProcess, print_writer, which_side, config);
				break;
				
			case "POPULATE-INFOBAR-IDENT":
				scorebug.setIdent_section(valueToProcess.split(",")[0].toUpperCase());
				populateScoreBugIdent(false, scorebug, print_writer, 1, match,session_selected_broadcaster);
				break;
			case "POPULATE-SCOREBUG":
				populateScoreBug(false, scorebug, print_writer, valueToProcess.split(",")[0],1, swapMatch,
						session_selected_broadcaster);
				processScoreBugPreview(whatToProcess, print_writer, 1, config);
				break;
				
			case "POPULATE-BUGS_DB":
				for(Bugs bug : kabaddiService.getBugs()) {
					if(bug.getBugId() == Integer.valueOf(valueToProcess.split(",")[1])) {
						populateBugsDb(print_writer, valueToProcess.split(",")[0], bug, session_selected_broadcaster);
					}
				}
				print_writer.println("-1 RENDERER PREVIEW SCENE*/Default/Overlays C:/Temp/Preview.png " + "anim_Infobar$Push 0.500 Anim_Bugs 1.000 "
						+ "Anim_Bugs$In_Out 0.500 Anim_Bugs$In_Out$In 0.500" + "\0");
				break;
			case "POPULATE-PLAYOFFTREE":
				populatePlayOffTree(print_writer,valueToProcess.split(",")[0],valueToProcess.split(",")[1], match, session_selected_broadcaster,kabaddiService,1);
				processFFPreview("FF_PLAYOFFTREE", print_writer, 1, config, match);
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
				populateFFMatchStats(print_writer,valueToProcess.split(",")[0],1, match, config);
				processFFPreview("FF_MATCHSTATS", print_writer, 1, config, match);
				break;
			case "POPULATE-FF-ORDER_OF_PLAY":
				populateFFOrderOfPlay(print_writer,valueToProcess.split(",")[0],valueToProcess.split(",")[1],valueToProcess.split(",")[2],
						valueToProcess.split(",")[3],KabaddiFunctions.processAllFixtures(kabaddiService),1, match, config);
				processFFPreview("ORDER_OF_PLAY", print_writer, 1, config, match);
				break;
			case "POPULATE-FF_FULL_PLAYER_SQUAD":
				populateFFFullPLayerSquad(print_writer,valueToProcess.split(",")[0],Integer.valueOf(valueToProcess.split(",")[1]),kabaddiService,1, match, config);
				processFFPreview("FF_FULL_PLAYER_SQUAD", print_writer, 1, config, match);
				break;
				
			case "POPULATE-FF-POINTS_TABLE":
				which_side = 1;
				LeagueTable leagueTable = null;
				
				String whichFFMenOrWomen= "";
				if(valueToProcess.split(",")[2].equalsIgnoreCase("men")) {
					whichFFMenOrWomen = "LeagueTableMen.xml";
				}else if(valueToProcess.split(",")[2].equalsIgnoreCase("women")) {
					whichFFMenOrWomen = "LeagueTableWomen.xml";
				}
				
				if(new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.LEAGUE_TABLE_DIRECTORY + whichFFMenOrWomen).exists()) {
					leagueTable = (LeagueTable)JAXBContext.newInstance(LeagueTable.class).createUnmarshaller().unmarshal(
							new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.LEAGUE_TABLE_DIRECTORY + whichFFMenOrWomen));
				}
				populatePointsTable(print_writer, valueToProcess.split(",")[0], valueToProcess.split(",")[1],valueToProcess.split(",")[2],
						leagueTable.getLeagueTeams(),match, kabaddiService, which_side);
				processFFPreview("POINTS_TABLE", print_writer, 1, config, match);
				break;
			case "POPULATE-TODAY_TOP_PERFORMER":
				populateTodayTopPerformer(print_writer,valueToProcess.split(",")[0],valueToProcess.split(",")[1], match, 
						kabaddiService, config);
				processFFPreview("LEADERBOARD", print_writer, 1, config, match);
				break;
			case "POPULATE-LEADERBOARD":
				populateLeaderBoard(print_writer,pastAndCurrMatchData,valueToProcess.split(",")[0],valueToProcess.split(",")[1],1, match, 
						kabaddiService, config);
				processFFPreview("LEADERBOARD", print_writer, 1, config, match);
				break;
			case "POPULATE-LT-LEADERBOARD":
				data = valueToProcess;
				
				if(which_graphics_onscreen != "SCOREBUG" && which_graphics_onscreen != "IDENT" && which_graphics_onscreen != "") {
					Lt_FF_WhichSide = 2;
				}else {
					Lt_FF_WhichSide = 1;
				}
				setPositionOfLT(print_writer, whatToProcess, 0, 1);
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
				populateFFTeams(print_writer, valueToProcess.split(",")[0], valueToProcess.split(",")[1], 1, kabaddiService.getTeams(), match, config);
				processFFPreview("FF_TEAMS", print_writer, 1, config, match);
				break;
			case "POPULATE-FF-DOUBLE_TEAMS":
				populateFFDoubleTeams(print_writer,valueToProcess.split(",")[0], 1, match, config);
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
				
			case "POPULATE-FF_TACTICAL":
				data = valueToProcess;
				if(which_graphics_onscreen == "FF_TACTICAL") {
					Lt_FF_WhichSide = 2;
				}else {
					Lt_FF_WhichSide = 1;
				}
				
				if(match.getHomeTeamId() == Integer.valueOf(valueToProcess.split(",")[1])) {
					Playing_Seven = match.getHomeSquad();
					LineUp_Team = match.getHomeTeam();
				}else if(match.getAwayTeamId() == Integer.valueOf(valueToProcess.split(",")[1])) {
					Playing_Seven = match.getAwaySquad();
					LineUp_Team = match.getAwayTeam();
				}
				
				populateFFTactical(print_writer,valueToProcess.split(",")[0], match, config, Lt_FF_WhichSide, kabaddiService);
				
				if(Lt_FF_WhichSide == 2) {
					print_writer.println("-1 RENDERER PREVIEW SCENE*" + valueToProcess.split(",")[0] + " C:/Temp/Preview.png " + "Change_Tactical 4.000 Change_Tactical$Header 1.000 "
							+ "Change_Tactical$Info 1.000 Change_Tactical$Players 4.000\0");
				}else {
					print_writer.println("-1 RENDERER PREVIEW SCENE*" + valueToProcess.split(",")[0] + " C:/Temp/Preview.png " + "anim_Tactical 7.680 anim_Tactical$LineUp 7.680 anim_Tactical$LineUp$In_Out 5.940 "
							+ "anim_Tactical$LineUp$In_Out$Essentials 5.940 anim_Tactical$LineUp$In_Out$Essentials$In 3.520 anim_Tactical$LineUp$In_Out$Header 5.940 "
							+ "anim_Tactical$LineUp$In_Out$Header$In 2.500 anim_Tactical$LineUp$In_Out$Info 5.940 anim_Tactical$LineUp$In_Out$Info$In 3.220 "
							+ "anim_Tactical$LineUp$In_Out$Players 5.940 anim_Tactical$LineUp$In_Out$Players$In 5.920" + "\0");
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
				populateFFTeamLineUp(print_writer,valueToProcess.split(",")[0], valueToProcess.split(",")[2], match, config, Lt_FF_WhichSide, kabaddiService);
				
				processFFPreview("FF_TEAM_LINEUP", print_writer, Lt_FF_WhichSide, config, match);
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
				populateFFSquad(print_writer,valueToProcess.split(",")[0],Integer.valueOf(valueToProcess.split(",")[1]) ,valueToProcess.split(",")[2], match, 
						config, Lt_FF_WhichSide, kabaddiService);
				
				processFFPreview("FF_SQUAD", print_writer, Lt_FF_WhichSide, config, match);
				break;
			}
			
		//scorebug	
		
		case "ANIMATE-IN-SCOREBUG": case "ANIMATE-IN-IDENT": case "ANIMATE-IN-DO_N_DIE_AWAY": case "ANIMATE-IN-SUPER_TACKLE_AWAY": case "ANIMATE-IN-SUPER_RAID_AWAY":
		case "ANIMATE-IN-ALL_OUT_AWAY": case "ANIMATE-IN-DO_N_DIE_HOME": case "ANIMATE-IN-SUPER_TACKLE_HOME": case "ANIMATE-IN-SUPER_RAID_HOME": case "ANIMATE-IN-ALL_OUT_HOME":
		case "ANIMATE-IN-BONUS_ON_HOME": case "ANIMATE-IN-BONUS_ON_AWAY":case "ANIMATE-IN-INFOBAR-H2H":case "ANIMATE-IN-INFOBAR-PB":
		case "ANIMATE-IN-INFOBAR-DEFENDER":case "ANIMATE-IN-INFOBAR-HOME_TIME_OUT":case "ANIMATE-IN-INFOBAR-AWAY_TIME_OUT":case "ANIMATE-RAIDER_STATS":
		case "ANIMATE-IN-INFOBAR-FREETEXT":
		//FF
		case "ANIMATE-IN-LEADERBOARD": case "ANIMATE-IN-TODAY_TOP_PERFORMER": case "ANIMATE-IN-PLAYOFFTREE":
		case "ANIMATE-IN-FF_MATCHID": case "ANIMATE-IN-FF_SCORELINE": case "ANIMATE-IN-FF_MATCH_PROMO": case "ANIMATE-IN-FF_MATCHSTATS": 
		case "ANIMATE-IN-FF_TEAMS": case "ANIMATE-IN-FF_HOME_PLAYERPROFILE": case "ANIMATE-IN-FF_AWAY_PLAYERPROFILE": case "ANIMATE-IN-FF_TEAM_LINEUP":
		case "ANIMATE-IN-FF_DOUBLE_TEAMS": case "ANIMATE-IN-FF_SQUAD": case "ANIMATE-IN-POINTS_TABLE": case "ANIMATE-IN-FF_SUBSTITUTES": 
		case "ANIMATE-IN-ORDER_OF_PLAY": case "ANIMATE-IN-FF_FULL_PLAYER_SQUAD": case "ANIMATE-IN-FF_TACTICAL":
		//LT
		case "ANIMATE-IN-NAMESUPER": case "ANIMATE-IN-NAMESUPER_PLAYER_HOME": case "ANIMATE-IN-NAMESUPER_PLAYER_AWAY":
		case "ANIMATE-IN-PLAYER_TACKLE_IN_MATCH": case "ANIMATE-IN-PLAYER_RAID_IN_MATCH": case "ANIMATE-IN-PLAYER_ALL_ROUND_IN_MATCH":
		case "ANIMATE-LT_GRAPHICS": case "ANIMATE-LT-MATCHID": case "ANIMATE-IN-LT_MATCH_PROMO": case "ANIMATE-IN-NAMESUPER_CARD":
		case "ANIMATE-LT-SCORELINE": case "ANIMATE-IN-THIS_SERIES_STATS_HOME": case "ANIMATE-IN-PLAYER_LAST_FIVE_RAID_IN_MATCH": case"ANIMATE-IN-LT-LEADERBOARD": 
		case "ANIMATE-IN-LT_TODAY_TOP_PERFORMER": case "ANIMATE-LT-STAFF": case "ANIMATE-IN-THIS_SERIES_SUPER_RAIDS_TACKLES":
		case "ANIMATE-IN-SUPER_POINT": case "ANIMATE-IN-SUPER_POINT_DIRECTORE":
		//BUG
		case "ANIMATE-IN-BUGS_DB":
			
		//Mini
		case "ANIMATE-MINI-POINTS_TABLE": case "ANIMATE-MINI-AS_STANDING":
			
		//ScoreBug Push In and Out
		case "INFOBAR-OUT": case "INFOBAR-IN": case "ANIMATE-IN-TEAM_FULLNAME": case "ANIMATE-IN-TEAM_STATUS_ON_OFF":
			
		//OUT-CLEAR COMMAND
		case "CLEAR-ALL": case "ANIMATE-OUT-SCOREBUG": case "ANIMATE-OUT": case "CANCEL_GFX":
		case "ANIMATE-OUT-SELECT_RAIDER": case "ANIMATE-OUT-SCOREBUG_STATS": case "ANIMATE-OUT-CLOCK":
			switch (whatToProcess.toUpperCase()) {
			case "INFOBAR-OUT":
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ShiftForFF START\0");
				break;
			case "INFOBAR-IN":
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ShiftForFF CONTINUE REVERSE\0");
				break;
			case "ANIMATE-IN-IDENT":
				if(scorebug.isScorebug_on_screen() == true) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$In_Out$Ident SHOW 1.500\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Ident_To_Normal CONTINUE REVERSE\0");
				}else {
					AnimateInGraphics(print_writer, "IDENT");
				}
				which_graphics_onscreen = "IDENT";
				scorebug.setScorebug_ident_on_screen(true);
				scorebug.setScorebug_on_screen(false);
				break;
			case "ANIMATE-IN-INFOBAR-FREETEXT":
				ScoreBugWhichTopStats(scorebug, print_writer, "FREETEXT");
				if(scorebug.getScorebug_last_freetext() != null && !scorebug.getScorebug_last_freetext().isEmpty()) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$FreeTextChange START\0");
					
					TimeUnit.MILLISECONDS.sleep(2000);
					populateScoreBugFreeText(false, scorebug, print_writer, 1, kabaddiService.getInfobarStats(), session_selected_broadcaster);
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$FreeTextChange SHOW 0.0\0");
				}else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$FreeText$In_Out START\0");
				}
				scorebug.setScorebug_last_freetext(scorebug.getScorebug_freetext());
				break;
			case "ANIMATE-IN-INFOBAR-PB":
				ScoreBugWhichTopStats(scorebug, print_writer, "PB");
				if(scorebug.getScorebug_last_PointBreak() != null && !scorebug.getScorebug_last_PointBreak().isEmpty()) {
					if(scorebug.getScorebug_last_PointBreak().equalsIgnoreCase(KabaddiUtil.HOME)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TeamStat$In_Out$Team1 CONTINUE\0");
					}else if(scorebug.getScorebug_last_PointBreak().equalsIgnoreCase(KabaddiUtil.AWAY)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TeamStat$In_Out$Team2 CONTINUE\0");
					}
				}
				
				if(scorebug.getScorebug_PointBreak().equalsIgnoreCase(KabaddiUtil.HOME)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TeamStat$In_Out$Team1 START\0");
				}else if(scorebug.getScorebug_PointBreak().equalsIgnoreCase(KabaddiUtil.AWAY)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TeamStat$In_Out$Team2 START\0");
				}
				scorebug.setScorebug_last_PointBreak(scorebug.getScorebug_PointBreak());
				break;
			case "ANIMATE-IN-INFOBAR-HOME_TIME_OUT":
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
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TimeOffCourt$In_Out$Team1 START\0");
						scorebug.setScorebug_home_time_out_on_screen(true);
					}
				}else {
					if(scorebug.isScorebug_away_time_out_on_screen() == false) {

						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TimeOffCourt$In_Out$Team2 START\0");
						scorebug.setScorebug_away_time_out_on_screen(true);
					}
				}
				break;
			case "ANIMATE-IN-INFOBAR-AWAY_TIME_OUT":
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
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TimeOffCourt$In_Out$Team2 START\0");
						scorebug.setScorebug_away_time_out_on_screen(true);
					}
				}else {
					if(scorebug.isScorebug_home_time_out_on_screen() == false) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TimeOffCourt$In_Out$Team1 START\0");
						scorebug.setScorebug_home_time_out_on_screen(true);
					}
				}
				break;
			case "ANIMATE-IN-INFOBAR-DEFENDER":
				ScoreBugWhichTopStats(scorebug, print_writer, "DEFENDER");
				
				if(scorebug.getScorebug_last_Defender() != null && !scorebug.getScorebug_last_Defender().isEmpty()) {
					if(scorebug.getScorebug_last_Defender().equalsIgnoreCase(KabaddiUtil.HOME)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$DefenderStat$In_Out$Team1 CONTINUE\0");
					}else if(scorebug.getScorebug_last_Defender().equalsIgnoreCase(KabaddiUtil.AWAY)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$DefenderStat$In_Out$Team2 CONTINUE\0");
					}
				}
				
				if(scorebug.getScorebug_Defender().equalsIgnoreCase(KabaddiUtil.HOME)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$DefenderStat$In_Out$Team1 START\0");
				}else if(scorebug.getScorebug_Defender().equalsIgnoreCase(KabaddiUtil.AWAY)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$DefenderStat$In_Out$Team2 START\0");
				}
				scorebug.setScorebug_last_Defender(scorebug.getScorebug_Defender());
				break;
			case "ANIMATE-IN-INFOBAR-H2H":
				ScoreBugWhichTopStats(scorebug, print_writer, "H2H");
				
				if(scorebug.getScorebug_last_h2h() != null && !scorebug.getScorebug_last_h2h().isEmpty()) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$HeadToHeadChange START\0");
					TimeUnit.MILLISECONDS.sleep(2000);
					populateScoreBugH2H(false, scorebug, print_writer, 1, swapMatch,session_selected_broadcaster);
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$HeadToHeadChange SHOW 0.0\0");
				}
				else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$HeadToHead$In_Out START\0");
				}
				scorebug.setScorebug_last_h2h(scorebug.getScorebug_h2h());
				break;
			case "ANIMATE-RAIDER_STATS":
				if(scorebug.isScorebug_on_screen() && scorebug.getScorebug_which_team_raid()!=null &&
						scorebug.getScorebug_which_team_raid().equalsIgnoreCase(KabaddiUtil.HOME)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$PlayerStat$In_Out$Team1 START \0");
				}else if(scorebug.isScorebug_on_screen() && scorebug.getScorebug_which_team_raid()!=null && 
						scorebug.getScorebug_which_team_raid().equalsIgnoreCase(KabaddiUtil.AWAY)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$PlayerStat$In_Out$Team2 START \0");
				}
				scorebug.setRaider_stat_on_screen(true);
				break;	
			case "ANIMATE-IN-SCOREBUG":
				if(scorebug.isScorebug_timer_on_screen() == true) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TImer SHOW 0.0\0");
				}else if(scorebug.isScorebug_timer_on_screen() == false) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TImer SHOW 0.500\0");
				}
				
				if(scorebug.isScorebug_team_fullname_on_screen() == true) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$FullName$Left SHOW 0.500\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$FullName$Right SHOW 0.500\0");
				}
				
				if(scorebug.isScorebug_ident_on_screen() == true) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Ident_To_Normal START\0");
					TimeUnit.MILLISECONDS.sleep(1500);
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$In_Out SHOW 1.520\0");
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
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$FullName START\0");
					scorebug.setScorebug_team_fullname_on_screen(true);
				}else if(scorebug.isScorebug_team_fullname_on_screen() == true) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$FullName CONTINUE\0");
					scorebug.setScorebug_team_fullname_on_screen(false);
				}
				break;
			case "ANIMATE-IN-TEAM_STATUS_ON_OFF":
				if(scorebug.isScorebug_team_status_on_screen() == false) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Status_On_Off START\0");
					scorebug.setScorebug_team_status_on_screen(true);
				}else if(scorebug.isScorebug_team_status_on_screen() == true) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Status_On_Off CONTINUE REVERSE\0");
					scorebug.setScorebug_team_status_on_screen(false);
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
			case "ANIMATE-IN-DO_N_DIE_AWAY": case "ANIMATE-IN-SUPER_RAID_AWAY": case "ANIMATE-IN-SUPER_TACKLE_AWAY": case "ANIMATE-IN-ALL_OUT_AWAY":
			case "ANIMATE-IN-BONUS_ON_AWAY":
				switch (whatToProcess.toUpperCase()) {
				case "ANIMATE-IN-DO_N_DIE_AWAY":
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Animations$Right$Do_Or_Die$txt_BigPoints*GEOM*TEXT SET " + 
							 "DO-OR-DIE"+ "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Animations$Right$Do_Or_Die$txt_BigPointsFlash*GEOM*TEXT SET " + 
							 "DO-OR-DIE"+ "\0");
					break;
				case "ANIMATE-IN-SUPER_RAID_AWAY":
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Animations$Right$Big_Points$txt_BigPoints*GEOM*TEXT SET " + 
							 "SUPER RAID"+ "\0");
					break;
				case "ANIMATE-IN-SUPER_TACKLE_AWAY":
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Animations$Right$Big_Points$txt_BigPoints*GEOM*TEXT SET " + 
							 "SUPER TACKLE ON"+ "\0");
					break;
				case "ANIMATE-IN-ALL_OUT_AWAY":
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Animations$Right$Big_Points$txt_BigPoints*GEOM*TEXT SET " + 
							 "ALL-OUT"+ "\0");
					break;
				case "ANIMATE-IN-BONUS_ON_AWAY":
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Animations$Right$Big_Points$txt_BigPoints*GEOM*TEXT SET " + 
							 "BONUS ON"+ "\0");
					break;
				}
				if(whatToProcess.equalsIgnoreCase("ANIMATE-IN-DO_N_DIE_AWAY")) {
					if(doOrDieOnScreen) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Right_Disruptives$Do_Or_Die CONTINUE\0");
						doOrDieOnScreen = false;
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Right_Disruptives$Do_Or_Die START\0");
						doOrDieOnScreen = true;
					}
				}else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Right_Disruptives$Big_Points START\0");
				}
				break;
			case "ANIMATE-IN-DO_N_DIE_HOME": case "ANIMATE-IN-SUPER_RAID_HOME": case "ANIMATE-IN-SUPER_TACKLE_HOME": case "ANIMATE-IN-ALL_OUT_HOME":
			case "ANIMATE-IN-BONUS_ON_HOME": 
				switch (whatToProcess.toUpperCase()) {
				case "ANIMATE-IN-DO_N_DIE_HOME":
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Animations$Left$Do_Or_Die$txt_BigPoints*GEOM*TEXT SET " + 
							 "DO-OR-DIE"+ "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Animations$Left$Do_Or_Die$txt_BigPointsFlash*GEOM*TEXT SET " + 
							 "DO-OR-DIE"+ "\0");
					break;
				case "ANIMATE-IN-SUPER_RAID_HOME":
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Animations$Left$Big_Points$txt_BigPoints*GEOM*TEXT SET " + 
							 "SUPER RAID"+ "\0");
					break;
				case "ANIMATE-IN-SUPER_TACKLE_HOME":
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Animations$Left$Big_Points$txt_BigPoints*GEOM*TEXT SET " + 
							 "SUPER TACKLE ON"+ "\0");
					break;
				case "ANIMATE-IN-ALL_OUT_HOME":
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Animations$Left$Big_Points$txt_BigPoints*GEOM*TEXT SET " + 
							 "ALL-OUT"+ "\0");
					break;
				case "ANIMATE-IN-BONUS_ON_HOME": 
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Animations$Left$Big_Points$txt_BigPoints*GEOM*TEXT SET " + 
							 "BONUS ON"+ "\0");
					break;
				}
				if(whatToProcess.equalsIgnoreCase("ANIMATE-IN-DO_N_DIE_HOME")) {
					if(doOrDieOnScreen) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Left_Disruptives$Do_Or_Die CONTINUE\0");
						doOrDieOnScreen = false;
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Left_Disruptives$Do_Or_Die START\0");
						doOrDieOnScreen = true;
					}
				}else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Left_Disruptives$Big_Points START\0");
				}
				break;
				
			case "ANIMATE-IN-LEADERBOARD": case "ANIMATE-IN-TODAY_TOP_PERFORMER": case "ANIMATE-IN-BUGS_DB":
			case "ANIMATE-IN-FF_MATCHID": case "ANIMATE-IN-FF_SCORELINE": case "ANIMATE-IN-FF_MATCH_PROMO": case "ANIMATE-IN-FF_MATCHSTATS": 
			case "ANIMATE-IN-FF_TEAMS": case "ANIMATE-IN-FF_HOME_PLAYERPROFILE": case "ANIMATE-IN-FF_AWAY_PLAYERPROFILE": case "ANIMATE-IN-FF_TEAM_LINEUP":
			case "ANIMATE-IN-FF_DOUBLE_TEAMS": case "ANIMATE-IN-FF_SQUAD": case "ANIMATE-IN-POINTS_TABLE": case "ANIMATE-IN-FF_SUBSTITUTES":
			case "ANIMATE-IN-ORDER_OF_PLAY": case "ANIMATE-IN-FF_FULL_PLAYER_SQUAD": case "ANIMATE-IN-FF_TACTICAL": case "ANIMATE-IN-PLAYOFFTREE":
				if(scorebug.isScorebug_on_screen() == true && which_graphics_onscreen == "SCOREBUG") {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ShiftForFF START\0");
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
				case "ANIMATE-IN-FF_FULL_PLAYER_SQUAD":
					AnimateInGraphics(print_writer, "FF_FULL_PLAYER_SQUAD");
					which_graphics_onscreen = "FF_FULL_PLAYER_SQUAD";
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
					if(which_graphics_onscreen == "FF_HOME_PLAYERPROFILE") {
						populateAnimation(print_writer, match, session_selected_broadcaster, which_graphics_onscreen, "FF_HOME_PLAYERPROFILE",
								kabaddiService,config,pastAndCurrMatchData);
					}else {
						AnimateInGraphics(print_writer, "FF_HOME_PLAYERPROFILE");
					}
					which_graphics_onscreen = "FF_HOME_PLAYERPROFILE";
					break;
				case "ANIMATE-IN-FF_AWAY_PLAYERPROFILE":
					if(which_graphics_onscreen == "FF_AWAY_PLAYERPROFILE") {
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
				case "ANIMATE-IN-PLAYOFFTREE":
					AnimateInGraphics(print_writer, "FF_PLAYOFFTREE");
					which_graphics_onscreen = "FF_PLAYOFFTREE";
					break;
				case "ANIMATE-IN-ORDER_OF_PLAY":
					AnimateInGraphics(print_writer, "ORDER_OF_PLAY");
					which_graphics_onscreen = "ORDER_OF_PLAY";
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
				case "ANIMATE-IN-FF_TACTICAL":
					if(which_graphics_onscreen == "FF_TACTICAL") {
						populateAnimation(print_writer, match, session_selected_broadcaster, which_graphics_onscreen, "FF_TACTICAL",
								kabaddiService,config,pastAndCurrMatchData);
					}else {
						AnimateInGraphics(print_writer, "FF_TACTICAL");
					}
					which_graphics_onscreen = "FF_TACTICAL";
					break;
				}
				break;
				
			case "ANIMATE-MINI-POINTS_TABLE":
				AnimateInGraphics(print_writer, "MINI_POINTS_TABLE");
				which_graphics_onscreen = "MINI_POINTS_TABLE";
				break;
			case "ANIMATE-MINI-AS_STANDING":
				AnimateInGraphics(print_writer, "MINI_AS_STANDING");
				which_graphics_onscreen = "MINI_AS_STANDING";
				break;
			
			case "ANIMATE-IN-PLAYER_LAST_FIVE_RAID_IN_MATCH":
				if (which_graphics_onscreen != "SCOREBUG" && which_graphics_onscreen != "IDENT" && which_graphics_onscreen != "") {
					populateAnimation(print_writer, match, session_selected_broadcaster, which_graphics_onscreen, "PLAYER_LAST_FIVE_RAID_IN_MATCH",
								kabaddiService,config,pastAndCurrMatchData);
				} else {
					AnimateInGraphics(print_writer, "PLAYER_LAST_FIVE_RAID_IN_MATCH");
					which_graphics_onscreen = "PLAYER_LAST_FIVE_RAID_IN_MATCH";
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
			//	AnimateInGraphics(print_writer, "NAMESUPER_DB");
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
			//	AnimateInGraphics(print_writer, "NAMESUPER_DB");
				which_graphics_onscreen = "LT-SCORELINE";
				break;
			case "ANIMATE-IN-NAMESUPER":
				if (which_graphics_onscreen != "SCOREBUG" && which_graphics_onscreen != "IDENT" && which_graphics_onscreen != "") {
					populateAnimation(print_writer, match, session_selected_broadcaster, which_graphics_onscreen, "NAMESUPER_DB",
							kabaddiService,config,pastAndCurrMatchData);
				} else {
					AnimateInGraphics(print_writer, "NAMESUPER_DB");
					which_graphics_onscreen = "NAMESUPER_DB";
				}
			//	AnimateInGraphics(print_writer, "NAMESUPER_DB");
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
					which_graphics_onscreen = "LT-LEADERBOARD";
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
					populateAnimation(print_writer, match, session_selected_broadcaster, which_graphics_onscreen, "LT-MATCHID",
							kabaddiService,config,pastAndCurrMatchData);
				} else {
					AnimateInGraphics(print_writer, "LT-MATCHID");
					which_graphics_onscreen = "LT-MATCHID";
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
					which_graphics_onscreen = "NAMESUPER_CARD";
				}
				which_graphics_onscreen = "NAMESUPER_CARD";
				break;
			case "CLEAR-ALL":
				clearAll(print_writer);
				
				scorebug.setScorebug_h2h("");
				scorebug.setScorebug_last_h2h("");
				scorebug.setScorebug_freetext("");
				scorebug.setScorebug_last_freetext("");
				scorebug.setScorebug_PointBreak("");
				
				scorebug.setScorebug_home_next_revival_on_screen(false);
				scorebug.setScorebug_away_next_revival_on_screen(false);

				which_graphics_onscreen = "";
				scorebug.setScorebug_on_screen(false);
				scorebug.setScorebug_ident_on_screen(false);
				which_side = 0;
				Lt_FF_WhichSide = 1;
				break;
			case "CANCEL_GFX":
				scorebug.setScorebug_h2h("");
				scorebug.setScorebug_last_h2h("");
				scorebug.setScorebug_freetext("");
				scorebug.setScorebug_last_freetext("");
				scorebug.setScorebug_PointBreak("");
				scorebug.setScorebug_last_PointBreak("");
				
				scorebug.setScorebug_Defender("");
				scorebug.setScorebug_last_Defender("");
				
				scorebug.setScorebug_home_next_revival_on_screen(false);
				scorebug.setScorebug_away_next_revival_on_screen(false);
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
				scorebug.setScorebug_on_screen(false);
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
				TimeUnit.MILLISECONDS.sleep(1000);
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$PlayerStat$In_Out$Team1 SHOW 0.0\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$PlayerStat$In_Out$Team2 SHOW 0.0\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Raider$In_Out$Team1$RaiderInfo SHOW 0.0\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Raider$In_Out$Team2$RaiderInfo SHOW 0.0\0");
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
				
				scorebug.setScorebug_h2h("");
				scorebug.setScorebug_last_h2h("");
				scorebug.setScorebug_freetext("");
				scorebug.setScorebug_last_freetext("");
				scorebug.setScorebug_PointBreak("");
				scorebug.setScorebug_Defender("");
				scorebug.setScorebug_last_Defender("");
				
				TimeUnit.MILLISECONDS.sleep(1000);
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TeamStat$In_Out$Team1 SHOW 0.0\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TeamStat$In_Out$Team2 SHOW 0.0\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$HeadToHead$In_Out SHOW 0.0\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$FreeText$In_Out SHOW 0.0\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$DefenderStat$In_Out$Team1 SHOW 0.0\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$DefenderStat$In_Out$Team2 SHOW 0.0\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TimeOffCourt$In_Out$Team1 SHOW 0.0\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TimeOffCourt$In_Out$Team2 SHOW 0.0\0");
				break;
			case "ANIMATE-OUT":
				switch (which_graphics_onscreen) {
				case "LEADERBOARD": case "TODAY_TOP_PERFORMER":
				case "FF_MATCHID": case "FF_SCORELINE": case "FF_MATCH_PROMO": case "FF_MATCHSTATS": case "FF_TEAMS": case "FF_HOME_PLAYERPROFILE":
				case "FF_AWAY_PLAYERPROFILE": case "FF_TEAM_LINEUP": case "FF_DOUBLE_TEAMS": case "FF_SQUAD": case "POINTS_TABLE": case "FF_SUBSTITUTES":
				case "BUGS_DB": case "ORDER_OF_PLAY": case "FF_FULL_PLAYER_SQUAD": case "FF_TACTICAL": case "FF_PLAYOFFTREE":
					AnimateOutGraphics(print_writer, which_graphics_onscreen);
					if(scorebug.isScorebug_on_screen() == true && which_graphics_onscreen != "SCOREBUG") {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ShiftForFF CONTINUE REVERSE\0");
						which_graphics_onscreen = "SCOREBUG";
					}else {
						which_graphics_onscreen = "";
					}
					break;
				
				case "NAMESUPER_DB": case "STAFF": case "THIS_SERIES_STATS_HOME": case "NAMESUPER_PLAYER_HOME": case "NAMESUPER_PLAYER_AWAY":
				case "PLAYER_TACKLE_IN_MATCH": case "PLAYER_RAID_IN_MATCH": case "PLAYER_ALL_ROUND_IN_MATCH": case "LT_GRAPHICS":
				case "LT_MATCH_PROMO": case "LT-MATCHID": case "NAMESUPER_CARD": case "LT-SCORELINE": case "PLAYER_LAST_FIVE_RAID_IN_MATCH": 
				case "LT-LEADERBOARD": case "SUPER_POINT": case "LT_TODAY_TOP_PERFORMER": case "MINI_POINTS_TABLE": case "MINI_AS_STANDING":
				case "THIS_SERIES_SUPER_RAIDS_TACKLES":
					AnimateOutGraphics(print_writer, which_graphics_onscreen);
					
					if(scorebug.isScorebug_on_screen() == true) {
						which_graphics_onscreen = "SCOREBUG";
					}else if(scorebug.isScorebug_ident_on_screen() == true) {
						which_graphics_onscreen = "IDENT";
					}else {
						which_graphics_onscreen = "";
					}
					
					break;
				}
				break;
			}
			break;
		}
		return null;
	}

	public void AnimateInGraphics(PrintWriter print_writer, String whichGraphic) throws InterruptedException {

		switch (whichGraphic) {
		case "RESET_OVERLAY":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar SHOW 0.0\0");
			break;
		case "IDENT":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$In_Out$Ident START\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*Loop START\0");
			break;
		case "SCOREBUG":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$In_Out$Normal START\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*Loop START\0");
			break;
		case "BUGS_DB":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Bugs$In_Out START\0");
			break;
		case "MINI_POINTS_TABLE": case "MINI_AS_STANDING":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Mini$InOut START\0");
			break;
			
		case "FF_TACTICAL":
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*anim_Tactical START\0");
			break;
			
		case "FF_HOME_PLAYERPROFILE": case "FF_AWAY_PLAYERPROFILE": case "FF_TEAM_LINEUP": case "FF_SQUAD": case "FF_DOUBLE_TEAMS":
		case "FF_SUBSTITUTES": case "POINTS_TABLE": case "FF_TEAMS": case "FF_MATCHSTATS": case "ORDER_OF_PLAY": case "FF_FULL_PLAYER_SQUAD":
		case "LEADERBOARD": case "FF_PLAYOFFTREE":
			print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_FullFrame$In_Out$Essentials START\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_FullFrame$In_Out$Base START\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_FullFrame$In_Out$Header START\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_FullFrame$In_Out$SubHeader START\0");
			switch (whichGraphic) {
			case "FF_HOME_PLAYERPROFILE": case "FF_AWAY_PLAYERPROFILE":
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_FullFrame$In_Out$Profile START\0");
				break;
			case "FF_TEAM_LINEUP":
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_FullFrame$In_Out$Team START\0");
				break;
			case "FF_SQUAD": case "FF_DOUBLE_TEAMS": case "FF_SUBSTITUTES":
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_FullFrame$In_Out$BothTeams START\0");
				break;
			case "POINTS_TABLE":
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_FullFrame$In_Out$Standings START\0");
				break;
			case "FF_TEAMS":
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_FullFrame$In_Out$Teams START\0");
				break;
			case "FF_MATCHSTATS":
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_FullFrame$In_Out$Global_Stats START\0");
				break;
			case "FF_PLAYOFFTREE":
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_FullFrame$In_Out$PlayOffTree START\0");
				break;
			case "ORDER_OF_PLAY":
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_FullFrame$In_Out$OrderOfPlay START\0");
				break;
			case "FF_FULL_PLAYER_SQUAD":
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_FullFrame$In_Out$Squad START\0");
				break;
			case "LEADERBOARD":
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_FullFrame$In_Out$LeaderBoard START\0");
				break;
			}
			print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*Loop START\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_Audio START\0");
			break;
			
		case "FF_MATCHID": case "FF_SCORELINE": case "FF_MATCH_PROMO":
			print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_Ident START\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*Loop START\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_Audio START\0");
			break;
			
		 case "TODAY_TOP_PERFORMER":
			print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_Fullframes$In_Out$Essentials START\0");
			switch (whichGraphic) {
		case "TODAY_TOP_PERFORMER":
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_Fullframes$In_Out$Header START\0");
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_Fullframes$In_Out$Main$LeaderBoard START\0");
			}
			print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*Loop START\0");
			break;
		case "LT-LEADERBOARD": case "LT_TODAY_TOP_PERFORMER":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LeaderBoard$Essentials START\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Audio START\0");
			break;
		case "PLAYER_LAST_FIVE_RAID_IN_MATCH":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Last_5_Raids$Essentials START\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Audio START\0");
			break;
		case "NAMESUPER_DB": case "NAMESUPER_PLAYER_HOME": case "NAMESUPER_PLAYER_AWAY": case "PLAYER_TACKLE_IN_MATCH":
		case "PLAYER_RAID_IN_MATCH": case "PLAYER_ALL_ROUND_IN_MATCH": case "LT_GRAPHICS": case "NAMESUPER_CARD":
		case "THIS_SERIES_STATS_HOME": case "STAFF": case "THIS_SERIES_SUPER_RAIDS_TACKLES":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Lower_Third$Essentials START\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Audio START\0");
			break;
		case "LT-MATCHID": case "LT_MATCH_PROMO": case "LT-SCORELINE":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LT_Ident$Essentials START\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Audio START\0");
			break;	
		 case "SUPER_POINT":
			 print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_SuperPoints$Essentials START\0");
			 print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*SuperPointAnimation START \0");
			 print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Audio START\0");
			 superDirectorOnScreen = true;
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
			
		case "FF_TACTICAL":
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*anim_Tactical CONTINUE\0");
			break;
			
		case "FF_HOME_PLAYERPROFILE": case "FF_AWAY_PLAYERPROFILE": case "FF_TEAM_LINEUP": case "FF_SQUAD": case "FF_DOUBLE_TEAMS":
		case "FF_SUBSTITUTES": case "POINTS_TABLE": case "FF_TEAMS": case "FF_MATCHSTATS": case "ORDER_OF_PLAY": case "FF_FULL_PLAYER_SQUAD":
		case "LEADERBOARD": case "FF_PLAYOFFTREE":
			switch (whichGraphic) {
			case "FF_TEAM_LINEUP":
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_FullFrame$In_Out$Team CONTINUE\0");
				break;
			case "FF_SQUAD": case "FF_DOUBLE_TEAMS": case "FF_SUBSTITUTES":
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_FullFrame$In_Out$BothTeams CONTINUE\0");
				break;
			case "FF_HOME_PLAYERPROFILE": case "FF_AWAY_PLAYERPROFILE":
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_FullFrame$In_Out$Profile CONTINUE\0");
				break;
			case "POINTS_TABLE":
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_FullFrame$In_Out$Standings CONTINUE\0");
				break;
			case "FF_TEAMS":
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_FullFrame$In_Out$Teams CONTINUE\0");
				break;
			case "FF_MATCHSTATS":
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_FullFrame$In_Out$Global_Stats CONTINUE\0");
				break;
			case "ORDER_OF_PLAY":
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_FullFrame$In_Out$OrderOfPlay CONTINUE\0");
				break;
			case "FF_FULL_PLAYER_SQUAD":
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_FullFrame$In_Out$Squad CONTINUE\0");
				break;
			case "LEADERBOARD":
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_FullFrame$In_Out$LeaderBoard START\0");
				break;
			}
			print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_FullFrame$In_Out$SubHeader CONTINUE\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_FullFrame$In_Out$Header CONTINUE\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_FullFrame$In_Out$Base CONTINUE\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_FullFrame$In_Out$Essentials CONTINUE\0");
			TimeUnit.MILLISECONDS.sleep(3000);
			print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_FullFrame SHOW 0.0\0");
			break;
		
		case "FF_MATCHID": case "FF_SCORELINE": case "FF_MATCH_PROMO":
			print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_Ident CONTINUE\0");
			TimeUnit.MILLISECONDS.sleep(3000);
			print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_Ident SHOW 0.0\0");
			break;
			
		case "TODAY_TOP_PERFORMER":
			switch (whichGraphic) {
		case "TODAY_TOP_PERFORMER":
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_Fullframes$In_Out$Header CONTINUE\0");
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_Fullframes$In_Out$Main$LeaderBoard CONTINUE\0");
				break;
			}
			print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_Fullframes$In_Out$Essentials CONTINUE\0");
			TimeUnit.MILLISECONDS.sleep(1000);
			print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_Fullframes SHOW 0.0\0");
			//print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_Fullframes$In_Out$Header START\0");
			break;
		case "LT-LEADERBOARD": case "LT_TODAY_TOP_PERFORMER":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LeaderBoard$Essentials CONTINUE\0");
			break;
		case "PLAYER_LAST_FIVE_RAID_IN_MATCH": 
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Last_5_Raids$Essentials$Out CONTINUE\0");
			break;	
		case "NAMESUPER_DB": case "NAMESUPER_PLAYER_HOME": case "NAMESUPER_PLAYER_AWAY": case "PLAYER_TACKLE_IN_MATCH":
		case "PLAYER_RAID_IN_MATCH": case "PLAYER_ALL_ROUND_IN_MATCH":  case "LT_GRAPHICS": case "NAMESUPER_CARD":
		case "THIS_SERIES_STATS_HOME": case "STAFF": case "THIS_SERIES_SUPER_RAIDS_TACKLES":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Lower_Third$Essentials CONTINUE\0");
			break;
		case "LT-MATCHID": case "LT_MATCH_PROMO": case "LT-SCORELINE":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LT_Ident$Essentials CONTINUE\0");
			break;	
		case "SUPER_POINT":
			 print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_SuperPoints$Essentials CONTINUE\0");
			 if(superDirectorOnScreen) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*SuperPointAnimation CONTINUE \0");
					superDirectorOnScreen = false;
			 }
			 break;
		}
		which_graphics_onscreen = "";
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
	        int baseIndex = (team.equals("Team1") ? (7 - i + 1) : i);
	        print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$" + team + "$Data$MatchStatus$img_Base$" + baseIndex + "*ALPHA*ALPHA SET " + alphaValue + "\0");
	    }
	}
	
	public ScoreBug populateScoreBugIdent(boolean is_this_updating, ScoreBug scorebug, PrintWriter print_writer,int which_side,Match match, 
			String selectedbroadcaster) throws IOException, InterruptedException, SAXException {
		if (match == null) {
			System.out.println("ERROR: ScoreBug -> Match is null");
		} else {
			
			switch(scorebug.getIdent_section()) {
			case "MATCH_VENUE":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Ident$CenterPart$Text$Top$Side" + which_side + "$txt_Top*GEOM*TEXT SET " + 
						match.getMatchIdent().toUpperCase() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Ident$CenterPart$Text$Bottom$Side" + which_side + "$txt_Bottom*GEOM*TEXT SET " + 
						match.getVenueName() + "\0");
				break;
			case "RESULT":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Ident$CenterPart$Text$Top$Side" + which_side + "$txt_Top*GEOM*TEXT SET " + 
						match.getMatchIdent() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Ident$CenterPart$Text$Bottom$Side" + which_side + "$txt_Bottom*GEOM*TEXT SET " + 
						match.getHomeTeamScore() + " - " + match.getAwayTeamScore()  + "\0");
				break;
			}
			
			if(is_this_updating == false) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Ident$Team1$TeamName$img_Text$txt_TeamFirstName*GEOM*TEXT SET " + 
						match.getHomeTeam().getTeamName2() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Ident$Team1$TeamName$img_Text$txt_TeamLastName*GEOM*TEXT SET " + 
						match.getHomeTeam().getTeamName3() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Ident$Team2$TeamName$img_Text$txt_TeamFirstName*GEOM*TEXT SET " + 
						match.getAwayTeam().getTeamName2() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Ident$Team2$TeamName$img_Text$txt_TeamLastName*GEOM*TEXT SET " + 
						match.getAwayTeam().getTeamName3() + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Ident$Team1$Logo$img_Badge*TEXTURE*IMAGE SET " + 
						logo_path + match.getHomeTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Ident$Team2$Logo$img_Badge*TEXTURE*IMAGE SET " + 
						logo_path + match.getAwayTeam().getTeamBadge() + "\0");
			}
		}
		return scorebug;
	}
	public ScoreBug populateScoreBug(boolean is_this_updating, ScoreBug scorebug, PrintWriter print_writer,String viz_sence_path,int which_side,Match match, 
			String selectedbroadcaster) throws IOException, InterruptedException, SAXException {
		if (match == null) {
			System.out.println("ERROR: ScoreBug -> Match is null");
		} else {
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Center$MainScoreGrp$Text$Bottom$Score1*GEOM*TEXT SET " + 
					match.getHomeTeamScore() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Center$MainScoreGrp$Text$Bottom$Score2*GEOM*TEXT SET " + 
					match.getAwayTeamScore() + "\0");
			
//			if(scorebug.isScorebug_on_screen() == true) {
//				if (scorebug.getHome_previous_score() < match.getHomeTeamScore()) {
//				    updateScoreAndAnimate(print_writer, scorebug.getHome_previous_score(), match.getHomeTeamScore(), "Left");
//				} else if (scorebug.getAway_previous_score() < match.getAwayTeamScore()) {
//				    updateScoreAndAnimate(print_writer, scorebug.getAway_previous_score(), match.getAwayTeamScore(), "Right");
//				}
//				TimeUnit.MILLISECONDS.sleep(1500);
//			}
			
			scorebug.setHome_previous_score(match.getHomeTeamScore());
			scorebug.setAway_previous_score(match.getAwayTeamScore());
			
			setPlayerAlpha(print_writer, match.getApi_Match().getHomeTeamStats().getNo_of_players_on_court(), "Team1");
			setPlayerAlpha(print_writer, match.getApi_Match().getAwayTeamStats().getNo_of_players_on_court(), "Team2");
			
			if(is_this_updating == false) {
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Team1$Data$img_Text$txt_TeamName*GEOM*TEXT SET " + 
						match.getHomeTeam().getTeamName1() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Team2$Data$img_Text$txt_TeamName*GEOM*TEXT SET " + 
						match.getAwayTeam().getTeamName1() + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Center$Logo1$img_Badge*TEXTURE*IMAGE SET " + 
						logo_path + match.getHomeTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Center$Logo2$img_Badge*TEXTURE*IMAGE SET " + 
						logo_path + match.getAwayTeam().getTeamBadge() + "\0");
				
				if(match.getClock().getMatchHalves().equalsIgnoreCase(KabaddiUtil.FIRST)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Center$MainScoreGrp$Text$Top$txt_GamePart"
							+ "*GEOM*TEXT SET " + "1st HALF" + "\0");
				}else if(match.getClock().getMatchHalves().equalsIgnoreCase(KabaddiUtil.SECOND)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Center$MainScoreGrp$Text$Top$txt_GamePart"
							+ "*GEOM*TEXT SET " + "2nd HALF" + "\0");
				}else if(match.getClock().getMatchHalves().equalsIgnoreCase("extra1")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Center$MainScoreGrp$Text$Top$txt_GamePart"
							+ "*GEOM*TEXT SET " + "5-5 RAIDS" + "\0");
				}else if(match.getClock().getMatchHalves().equalsIgnoreCase("extra2")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Center$MainScoreGrp$Text$Top$txt_GamePart"
							+ "*GEOM*TEXT SET " + "GOLDEN RAID" + "\0");
				}else if(match.getClock().getMatchHalves().equalsIgnoreCase("half")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Center$MainScoreGrp$Text$Top$txt_GamePart"
							+ "*GEOM*TEXT SET " + "HALF TIME" + "\0");
				}else if(match.getClock().getMatchHalves().equalsIgnoreCase("full")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Center$MainScoreGrp$Text$Top$txt_GamePart"
							+ "*GEOM*TEXT SET " + "FULL TIME" + "\0");
				}
				
				if((match.getClock().getMatchHalves().equalsIgnoreCase("extra1") || match.getClock().getMatchHalves().equalsIgnoreCase("extra2"))) {
					scorebug.setScorebug_timer_on_screen(false);
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Status_On_Off SHOW 1.000\0");
				}else {
					scorebug.setScorebug_timer_on_screen(true);
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$Status_On_Off SHOW 0.0\0");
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
			//Team team = kabaddiservice.getTeams().stream().filter(tms -> tms.getTeamId() == player.getTeamId()).findAny().orElse(null);
			
			if(scorebug.getScorebug_which_team_raid().equalsIgnoreCase(KabaddiUtil.HOME)) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Raider_Grp$Team1$txt_Number*GEOM*TEXT SET " + 
						player.getJersey_number() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Raider_Grp$Team1$txt_FirstName*GEOM*TEXT SET " + 
						player.getFirstname().toUpperCase() + "\0");
				if(player.getSurname() != null) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Raider_Grp$Team1$txt_LastName*GEOM*TEXT SET " + 
							player.getSurname().toUpperCase() + "\0");
				}else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Raider_Grp$Team1$txt_LastName*GEOM*TEXT SET " + 
							"" + "\0");
				}
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Raider_Grp$Team1$txt_Desgnation*GEOM*TEXT SET " + 
						"RAIDER" + "\0");
				
				//STATS
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$PlayerStatGrp$Team1$Stats$Side1$txt_Title1*GEOM*TEXT SET " + 
						"RAIDS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$PlayerStatGrp$Team1$Stats$Side1$txt_Title2*GEOM*TEXT SET " + 
						"RAID POINTS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$PlayerStatGrp$Team1$Stats$Side1$txt_Title3*GEOM*TEXT SET " + 
						"RAID SR" + "\0");
				
				
				
				for(PlayerStats plyrStat : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
					if(plyrStat.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$PlayerStatGrp$Team1$Stats$Side1$txt_Figure1*GEOM*TEXT SET " + 
								plyrStat.getRaids().get(0).getTotalRaids() + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$PlayerStatGrp$Team1$Stats$Side1$txt_Figure2*GEOM*TEXT SET " + 
								plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
						
						if(plyrStat.getRaids().get(0).getTotalRaids() > 0) {
							double sr_val = (((double)plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() / 
									(double)plyrStat.getRaids().get(0).getTotalRaids()) * 100);
							
							if(sr_val > 0) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$PlayerStatGrp$Team1$Stats$Side1$txt_Figure3*GEOM*TEXT SET " + 
										(int)sr_val + "\0");
							}else {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$PlayerStatGrp$Team1$Stats$Side1$txt_Figure3*GEOM*TEXT SET " + 
										"-" + "\0");
							}
						}else {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$PlayerStatGrp$Team1$Stats$Side1$txt_Figure3*GEOM*TEXT SET " + 
									"-" + "\0");
						}
					}
				}
				
			}else if(scorebug.getScorebug_which_team_raid().equalsIgnoreCase(KabaddiUtil.AWAY)) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Raider_Grp$Team2$txt_Number*GEOM*TEXT SET " + 
						player.getJersey_number() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Raider_Grp$Team2$txt_FirstName*GEOM*TEXT SET " + 
						player.getFirstname().toUpperCase() + "\0");
				if(player.getSurname() != null) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Raider_Grp$Team2$txt_LastName*GEOM*TEXT SET " + 
							player.getSurname().toUpperCase() + "\0");
				}else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Raider_Grp$Team2$txt_LastName*GEOM*TEXT SET " + 
							"" + "\0");
				}
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$Raider_Grp$Team2$txt_Desgnation*GEOM*TEXT SET " + 
						"RAIDER" + "\0");
				
				//STATS
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$PlayerStatGrp$Team2$Stats$Side1$txt_Title1*GEOM*TEXT SET " + 
						"RAIDS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$PlayerStatGrp$Team2$Stats$Side1$txt_Title2*GEOM*TEXT SET " + 
						"RAID POINTS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$PlayerStatGrp$Team2$Stats$Side1$txt_Title3*GEOM*TEXT SET " + 
						"RAID SR" + "\0");
				
				
				
				for(PlayerStats plyrStat : match.getApi_Match().getAwayTeamStats().getPlayerStats()) {
					if(plyrStat.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$PlayerStatGrp$Team2$Stats$Side1$txt_Figure1*GEOM*TEXT SET " + 
								plyrStat.getRaids().get(0).getTotalRaids() + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$PlayerStatGrp$Team2$Stats$Side1$txt_Figure2*GEOM*TEXT SET " + 
								plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
						
						if(plyrStat.getRaids().get(0).getTotalRaids() > 0) {
							double sr_val = (((double)plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() / 
									(double)plyrStat.getRaids().get(0).getTotalRaids()) * 100);
							
							if(sr_val > 0) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$PlayerStatGrp$Team2$Stats$Side1$txt_Figure3*GEOM*TEXT SET " + 
										(int)sr_val + "\0");
							}else {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$PlayerStatGrp$Team2$Stats$Side1$txt_Figure3*GEOM*TEXT SET " + 
										"-" + "\0");
							}
						}else {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$PlayerStatGrp$Team2$Stats$Side1$txt_Figure3*GEOM*TEXT SET " + 
									"-" + "\0");
						}
					}
				}
			}
		}
		return scorebug;
	}
	
	public ScoreBug populateScoreBugH2H(boolean is_this_updating, ScoreBug scorebug, PrintWriter print_writer,int which_side, Match match, 
			String selectedbroadcaster) throws IOException, InterruptedException, SAXException {
		if (match == null) {
			System.out.println("ERROR: ScoreBug -> Match is null");
		} else {
			
			switch(scorebug.getScorebug_h2h()) {
			case "FIVE":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure1*GEOM*TEXT SET " + 
						match.getApi_Match().getHomeTeamStats().getPointsNminutes().getFive() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Title*GEOM*TEXT SET " + 
						"POINTS IN LAST 5 MINS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure2*GEOM*TEXT SET " + 
						match.getApi_Match().getAwayTeamStats().getPointsNminutes().getFive() + "\0");
				break;
			case "TEN":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure1*GEOM*TEXT SET " + 
						match.getApi_Match().getHomeTeamStats().getPointsNminutes().getTen() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Title*GEOM*TEXT SET " + 
						"POINTS IN LAST 10 MINS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure2*GEOM*TEXT SET " + 
						match.getApi_Match().getAwayTeamStats().getPointsNminutes().getTen() + "\0");
				break;
			case "ALL_OUT":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure1*GEOM*TEXT SET " + 
						match.getApi_Match().getHomeTeamStats().getPoints().get(0).getAll_out_points() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Title*GEOM*TEXT SET " + 
						"ALL OUT POINTS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure2*GEOM*TEXT SET " + 
						match.getApi_Match().getAwayTeamStats().getPoints().get(0).getAll_out_points() + "\0");
				break;
			case "BOUNS_POINTS":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure1*GEOM*TEXT SET " + 
						match.getApi_Match().getHomeTeamStats().getPoints().get(0).getRaid_points().get(0).getRaidBounsPoints() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Title*GEOM*TEXT SET " + 
						"BOUNS POINTS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure2*GEOM*TEXT SET " + 
						match.getApi_Match().getAwayTeamStats().getPoints().get(0).getRaid_points().get(0).getRaidBounsPoints() + "\0");
				break;
			case "RAID_POINTS":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure1*GEOM*TEXT SET " + 
						match.getApi_Match().getHomeTeamStats().getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Title*GEOM*TEXT SET " + 
						"RAID POINTS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure2*GEOM*TEXT SET " + 
						match.getApi_Match().getAwayTeamStats().getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
				break;
			case "UNSUCCESSFUL_RAIDS":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure1*GEOM*TEXT SET " + 
						match.getApi_Match().getHomeTeamStats().getRaids().get(0).getUnsuccessfulRaids() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Title*GEOM*TEXT SET " + 
						"UNSUCCESSFUL RAIDS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure2*GEOM*TEXT SET " + 
						match.getApi_Match().getAwayTeamStats().getRaids().get(0).getUnsuccessfulRaids() + "\0");
				break;
			case "SUCCESSFUL_RAIDS":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure1*GEOM*TEXT SET " + 
						match.getApi_Match().getHomeTeamStats().getRaids().get(0).getSuccessfulRaids() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Title*GEOM*TEXT SET " + 
						"SUCCESSFUL RAIDS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure2*GEOM*TEXT SET " + 
						match.getApi_Match().getAwayTeamStats().getRaids().get(0).getSuccessfulRaids() + "\0");
				break;
			case "SUPER_RAIDS":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure1*GEOM*TEXT SET " + 
						match.getApi_Match().getHomeTeamStats().getRaids().get(0).getSuperRaids() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Title*GEOM*TEXT SET " + 
						"SUPER RAIDS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure2*GEOM*TEXT SET " + 
						match.getApi_Match().getAwayTeamStats().getRaids().get(0).getSuperRaids() + "\0");
				break;
			case "TACKLE_POINTS":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure1*GEOM*TEXT SET " + 
						match.getApi_Match().getHomeTeamStats().getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Title*GEOM*TEXT SET " + 
						"TACKLE POINTS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure2*GEOM*TEXT SET " + 
						match.getApi_Match().getAwayTeamStats().getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
				break;
			case "UNSUCCESSFUL_TACKLES":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure1*GEOM*TEXT SET " + 
						match.getApi_Match().getHomeTeamStats().getTackles().get(0).getUnsuccessfulTackles() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Title*GEOM*TEXT SET " + 
						"UNSUCCESSFUL TACKLES" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure2*GEOM*TEXT SET " + 
						match.getApi_Match().getAwayTeamStats().getTackles().get(0).getUnsuccessfulTackles() + "\0");
				break;
			case "SUCCESSFUL_TACKLES":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure1*GEOM*TEXT SET " + 
						match.getApi_Match().getHomeTeamStats().getTackles().get(0).getSuccessfulTackles() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Title*GEOM*TEXT SET " + 
						"SUCCESSFUL TACKLES" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure2*GEOM*TEXT SET " + 
						match.getApi_Match().getAwayTeamStats().getTackles().get(0).getSuccessfulTackles() + "\0");
				break;
			case "SUPER_TACKLE":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure1*GEOM*TEXT SET " + 
						match.getApi_Match().getHomeTeamStats().getTackles().get(0).getSuperTackles() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Title*GEOM*TEXT SET " + 
						"SUPER TACKLES" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$HeadToHeadGrp$HeadToHead$Stats$Side" + which_side + "$txt_Figure2*GEOM*TEXT SET " + 
						match.getApi_Match().getAwayTeamStats().getTackles().get(0).getSuperTackles() + "\0");
				break;
			}
		}
		return scorebug;
	}
	
	public ScoreBug populateScoreBugPointBreak(boolean is_this_updating, ScoreBug scorebug, PrintWriter print_writer,int which_side,Match match, 
			String selectedbroadcaster) throws IOException, InterruptedException, SAXException {
		if (match == null) {
			System.out.println("ERROR: ScoreBug -> Match is null");
		} else {
			
			switch(scorebug.getScorebug_PointBreak()) {
			case KabaddiUtil.HOME:
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$TeamStatGrp$Team1$Stats$Side1$txt_Title*GEOM*TEXT SET " + 
						"POINTS BREAK-UP" + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$TeamStatGrp$Team1$Stats$Side1$txt_Title1*GEOM*TEXT SET " + 
						"RAIDS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$TeamStatGrp$Team1$Stats$Side1$txt_Title2*GEOM*TEXT SET " + 
						"TACKLES" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$TeamStatGrp$Team1$Stats$Side1$txt_Title3*GEOM*TEXT SET " + 
						"OTHER" + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$TeamStatGrp$Team1$Stats$Side1$txt_Figure1*GEOM*TEXT SET " + 
						match.getApi_Match().getHomeTeamStats().getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$TeamStatGrp$Team1$Stats$Side1$txt_Figure2*GEOM*TEXT SET " + 
						match.getApi_Match().getHomeTeamStats().getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$TeamStatGrp$Team1$Stats$Side1$txt_Figure3*GEOM*TEXT SET " + 
						(match.getApi_Match().getHomeTeamStats().getPoints().get(0).getExtra_points() + 
								match.getApi_Match().getHomeTeamStats().getPoints().get(0).getAll_out_points()) + "\0");
				break;
			case KabaddiUtil.AWAY:
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$TeamStatGrp$Team2$Stats$Side1$txt_Title*GEOM*TEXT SET " + 
						"POINTS BREAK-UP" + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$TeamStatGrp$Team2$Stats$Side1$txt_Title1*GEOM*TEXT SET " + 
						"RAIDS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$TeamStatGrp$Team2$Stats$Side1$txt_Title2*GEOM*TEXT SET " + 
						"TACKLES" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$TeamStatGrp$Team2$Stats$Side1$txt_Title3*GEOM*TEXT SET " + 
						"OTHER" + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$TeamStatGrp$Team2$Stats$Side1$txt_Figure1*GEOM*TEXT SET " + 
						match.getApi_Match().getAwayTeamStats().getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$TeamStatGrp$Team2$Stats$Side1$txt_Figure2*GEOM*TEXT SET " + 
						match.getApi_Match().getAwayTeamStats().getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$TeamStatGrp$Team2$Stats$Side1$txt_Figure3*GEOM*TEXT SET " + 
						(match.getApi_Match().getAwayTeamStats().getPoints().get(0).getExtra_points() + 
								match.getApi_Match().getAwayTeamStats().getPoints().get(0).getAll_out_points()) + "\0");
				break;
			}
		}
		return scorebug;
	}
	public ScoreBug populateScoreBugDefender(boolean is_this_updating, ScoreBug scorebug, PrintWriter print_writer, int ApiPlayerId, int which_side,Match match, 
			KabaddiService kabaddiservice, String selectedbroadcaster) throws IOException, InterruptedException, SAXException {
		if (match == null) {
			System.out.println("ERROR: ScoreBug -> Match is null");
		} else {
			
			Player player = kabaddiservice.getAllPlayer().stream().filter(plyrs -> Integer.valueOf(plyrs.getPlayerAPIId()) == ApiPlayerId).findAny().orElse(null);
			
			switch(scorebug.getScorebug_Defender()) {
			case KabaddiUtil.HOME:
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$DefenderStatGrp$Team1$Stats$Side" + which_side + "$PlayerName$txt_Number"
						+ "*GEOM*TEXT SET " + player.getJersey_number() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$DefenderStatGrp$Team1$Stats$Side" + which_side + "$PlayerName$txt_FirstName"
						+ "*GEOM*TEXT SET " + player.getFirstname() + "\0");
				if(player.getSurname() != null) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$DefenderStatGrp$Team1$Stats$Side" + which_side + "$PlayerName$txt_Lastname"
							+ "*GEOM*TEXT SET " + player.getSurname() + "\0");
				}else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$DefenderStatGrp$Team1$Stats$Side" + which_side + "$PlayerName$txt_Lastname"
							+ "*GEOM*TEXT SET " + "" + "\0");
				}
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$DefenderStatGrp$Team1$Stats$Side" + which_side + "$txt_Title1*GEOM*TEXT SET " + 
						"TACKLES" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$DefenderStatGrp$Team1$Stats$Side" + which_side + "$txt_Title2*GEOM*TEXT SET " + 
						"TACKLE PTS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$DefenderStatGrp$Team1$Stats$Side" + which_side + "$txt_Title3*GEOM*TEXT SET " + 
						"TACKLE SR" + "\0");
				
				for(PlayerStats plyrStat : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
					if(plyrStat.getPlayerId() == ApiPlayerId) {
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$DefenderStatGrp$Team1$Stats$Side" + which_side + "$txt_Figure1*GEOM*TEXT SET " + 
								plyrStat.getTackles().get(0).getTotalTackles() + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$DefenderStatGrp$Team1$Stats$Side" + which_side + "$txt_Figure2*GEOM*TEXT SET " + 
								plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
						
						if(plyrStat.getTackles().get(0).getTotalTackles() > 0) {
							double sr_val = (((double)plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() / 
									(double)plyrStat.getTackles().get(0).getTotalTackles()) * 100);
							
							if(sr_val > 0) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$DefenderStatGrp$Team1$Stats$Side" + which_side + 
										"$txt_Figure3*GEOM*TEXT SET " + (int)sr_val + "\0");
							}else {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$DefenderStatGrp$Team1$Stats$Side" + which_side + 
										"$txt_Figure3*GEOM*TEXT SET " + "-" + "\0");
							}
						}else {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$DefenderStatGrp$Team1$Stats$Side" + which_side + 
									"$txt_Figure3*GEOM*TEXT SET " + "-" + "\0");
						}
					}
				}
				
				break;
			case KabaddiUtil.AWAY:
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$DefenderStatGrp$Team2$Stats$Side" + which_side + "$PlayerName$txt_Number"
						+ "*GEOM*TEXT SET " + player.getJersey_number() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$DefenderStatGrp$Team2$Stats$Side" + which_side + "$PlayerName$txt_FirstName"
						+ "*GEOM*TEXT SET " + player.getFirstname() + "\0");
				if(player.getSurname() != null) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$DefenderStatGrp$Team2$Stats$Side" + which_side + "$PlayerName$txt_Lastname"
							+ "*GEOM*TEXT SET " + player.getSurname() + "\0");
				}else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$DefenderStatGrp$Team2$Stats$Side" + which_side + "$PlayerName$txt_Lastname"
							+ "*GEOM*TEXT SET " + "" + "\0");
				}
				
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$DefenderStatGrp$Team2$Stats$Side" + which_side + "$txt_Title1*GEOM*TEXT SET " + 
						"TACKLES" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$DefenderStatGrp$Team2$Stats$Side" + which_side + "$txt_Title2*GEOM*TEXT SET " + 
						"TACKLE PTS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$DefenderStatGrp$Team2$Stats$Side" + which_side + "$txt_Title3*GEOM*TEXT SET " + 
						"TACKLE SR" + "\0");
				
				for(PlayerStats plyrStat : match.getApi_Match().getAwayTeamStats().getPlayerStats()) {
					if(plyrStat.getPlayerId() == ApiPlayerId) {
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$DefenderStatGrp$Team2$Stats$Side" + which_side + "$txt_Figure1*GEOM*TEXT SET " + 
								plyrStat.getTackles().get(0).getTotalTackles() + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$DefenderStatGrp$Team2$Stats$Side" + which_side + "$txt_Figure2*GEOM*TEXT SET " + 
								plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
						
						if(plyrStat.getTackles().get(0).getTotalTackles() > 0) {
							double sr_val = (((double)plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() / 
									(double)plyrStat.getTackles().get(0).getTotalTackles()) * 100);
							
							if(sr_val > 0) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$DefenderStatGrp$Team2$Stats$Side" + which_side + 
										"$txt_Figure3*GEOM*TEXT SET " + (int)sr_val + "\0");
							}else {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$DefenderStatGrp$Team2$Stats$Side" + which_side + 
										"$txt_Figure3*GEOM*TEXT SET " + "-" + "\0");
							}
						}else {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$DefenderStatGrp$Team2$Stats$Side" + which_side + 
									"$txt_Figure3*GEOM*TEXT SET " + "-" + "\0");
						}
					}
				}
				break;
			}
		}
		return scorebug;
	}
	public ScoreBug populateScoreBugFreeText(boolean is_this_updating, ScoreBug scorebug, PrintWriter print_writer, int which_side, List<InfobarStats> freeTexts, 
			String selectedbroadcaster) throws IOException, InterruptedException, SAXException {
		
		for(InfobarStats freetext : freeTexts) {
			if(freetext.getOrder() == Integer.valueOf(scorebug.getScorebug_freetext())) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$FreeTextGrp$FreeText$Stats$Side" + which_side + "$txt_Title1*GEOM*TEXT SET " + 
						freetext.getText1() + "\0");
			}
		}
		return scorebug;
	}
	public ScoreBug populateScoreBugNextRevival(boolean is_this_updating, ScoreBug scorebug, PrintWriter print_writer, String which_team, Match match,
			List<Player> players, String selectedbroadcaster) throws IOException, InterruptedException, SAXException {
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$NextRevival$Team1$Stats$Side1$txt_Title*GEOM*TEXT SET " + 
				"NEXT REVIVAL" + "\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$NextRevival$Team2$Stats$Side1$txt_Title*GEOM*TEXT SET " + 
				"NEXT REVIVAL" + "\0");
		
		switch(which_team) {
		case KabaddiUtil.HOME:
			for(PlayerStats playr : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
				if(!playr.getPlayer_revival_order().isEmpty() && Integer.valueOf(playr.getPlayer_revival_order()) == 1) {
					
					Player player = players.stream().filter(plyrs -> Integer.valueOf(plyrs.getPlayerAPIId()) == playr.getPlayerId()).findAny().orElse(null);
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$NextRevival$Team1$Stats$Side1$Name$txt_Number*GEOM*TEXT SET " + 
							player.getJersey_number() + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$NextRevival$Team1$Stats$Side1$Name$txt_FirstName*GEOM*TEXT SET " + 
							player.getFirstname() + "\0");
					if(player.getSurname() != null) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$NextRevival$Team1$Stats$Side1$Name$txt_LastName*GEOM*TEXT SET " + 
								player.getSurname() + "\0");
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$NextRevival$Team1$Stats$Side1$Name$txt_LastName*GEOM*TEXT SET " + 
								"" + "\0");
					}
					break;
				}
			}
			break;
		case KabaddiUtil.AWAY:
			for(PlayerStats playr : match.getApi_Match().getAwayTeamStats().getPlayerStats()) {
				if(!playr.getPlayer_revival_order().isEmpty() && Integer.valueOf(playr.getPlayer_revival_order()) == 1) {
					
					Player player = players.stream().filter(plyrs -> Integer.valueOf(plyrs.getPlayerAPIId()) == playr.getPlayerId()).findAny().orElse(null);
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$NextRevival$Team2$Stats$Side1$Name$txt_Number*GEOM*TEXT SET " + 
							player.getJersey_number() + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$NextRevival$Team2$Stats$Side1$Name$txt_FirstName*GEOM*TEXT SET " + 
							player.getFirstname() + "\0");
					if(player.getSurname() != null) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$NextRevival$Team2$Stats$Side1$Name$txt_LastName*GEOM*TEXT SET " + 
								player.getSurname() + "\0");
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$NextRevival$Team2$Stats$Side1$Name$txt_LastName*GEOM*TEXT SET " + 
								"" + "\0");
					}
					break;
				}
			}
			break;
		}
		return scorebug;
	}
	public ScoreBug populateScoreBugHomeTimeOut(boolean is_this_updating, ScoreBug scorebug, PrintWriter print_writer, Match match, 
			KabaddiService kabaddiservice, String selectedbroadcaster) throws IOException, InterruptedException, SAXException 
	{
		
		if(is_this_updating == false) {
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$TimeOffCourt$Team1$Stats$Side1$Name$txt_Title*GEOM*TEXT SET " + 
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
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$TimeOffCourt$Team1$Stats$Side1$Name$txt_Number*GEOM*TEXT SET " + 
					player.getJersey_number() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$TimeOffCourt$Team1$Stats$Side1$Name$txt_FirstName*GEOM*TEXT SET " + 
					player.getFirstname() + "\0");
			if(player.getSurname() != null) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$TimeOffCourt$Team1$Stats$Side1$Name$txt_LastName*GEOM*TEXT SET " + 
						player.getSurname() + "\0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$TimeOffCourt$Team1$Stats$Side1$Name$txt_LastName*GEOM*TEXT SET " + 
						"" + "\0");
			}
		}
		return scorebug;
	}
	public ScoreBug populateScoreBugAwayTimeOut(boolean is_this_updating, ScoreBug scorebug, PrintWriter print_writer, Match match, 
		KabaddiService kabaddiservice,String selectedbroadcaster) throws 
		IOException, InterruptedException, SAXException {
		
		if(is_this_updating == false) {
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$TimeOffCourt$Team2$Stats$Side1$Name$txt_Title*GEOM*TEXT SET " + 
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
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$TimeOffCourt$Team2$Stats$Side1$Name$txt_Number*GEOM*TEXT SET " + 
					player.getJersey_number() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$TimeOffCourt$Team2$Stats$Side1$Name$txt_FirstName*GEOM*TEXT SET " + 
					player.getFirstname() + "\0");
			if(player.getSurname() != null) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$TimeOffCourt$Team2$Stats$Side1$Name$txt_LastName*GEOM*TEXT SET " + 
						player.getSurname() + "\0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Infobar$Normal$TimeOffCourt$Team2$Stats$Side1$Name$txt_LastName*GEOM*TEXT SET " + 
						"" + "\0");
			}
		}
		
//		if(match.getClock().getMatchTimeStatus().equalsIgnoreCase(KabaddiUtil.PAUSE) && scorebug.getScorebug_Time_out_Start().equalsIgnoreCase(KabaddiUtil.START)) {
//			print_writer.println("-1 CLOCK4 STOP\0");
//			scorebug.setScorebug_Time_out_Start(KabaddiUtil.PAUSE);
//		}
//		else if(match.getClock().getMatchTimeStatus().equalsIgnoreCase(KabaddiUtil.START) && scorebug.getScorebug_Time_out_Start().equalsIgnoreCase(KabaddiUtil.PAUSE)) {
//			print_writer.println("-1 CLOCK4 CONT\0");
//			scorebug.setScorebug_Time_out_Start(KabaddiUtil.START);
//		}
//		else if(match.getClock().getMatchTimeStatus().equalsIgnoreCase(KabaddiUtil.PAUSE) && scorebug.getScorebug_Time_out_Start().equalsIgnoreCase(KabaddiUtil.PAUSE)) {
//			print_writer.println("-1 CLOCK4 STOP\0");
//		}
		
		return scorebug;
	}
	
	public void populateBugsDb(PrintWriter print_writer, String viz_scene, Bugs bug, String selectedbroadcaster) {
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Bugs$Gfx_Bug$Position_With_Infobar$Select_BugStyle$2$txt_Stat1*ACTIVE SET 0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Bugs$Gfx_Bug$Position_With_Infobar$Select_BugStyle$2$txt_Value1*ACTIVE SET 0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Bugs$Gfx_Bug$Position_With_Infobar$Select_BugStyle$2$txt_Stat2*ACTIVE SET 0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Bugs$Gfx_Bug$Position_With_Infobar$Select_BugStyle$2$txt_Value2*ACTIVE SET 0\0");
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Bugs$Gfx_Bug$Position_With_Infobar$Select_BugStyle$1$txt_Info*GEOM*TEXT SET " + 
				bug.getText1() + "\0");
		
		if(bug.getText2() != null && bug.getText3() != null && bug.getText4() != null && bug.getText5() != null) {
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Bugs$Gfx_Bug$Position_With_Infobar$Select_BugStyle*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Bugs$Gfx_Bug$Position_With_Infobar$Select_BugStyle$2$txt_Stat1*ACTIVE SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Bugs$Gfx_Bug$Position_With_Infobar$Select_BugStyle$2$txt_Stat1*GEOM*TEXT SET " + 
					bug.getText2() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Bugs$Gfx_Bug$Position_With_Infobar$Select_BugStyle$2$txt_Value1*ACTIVE SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Bugs$Gfx_Bug$Position_With_Infobar$Select_BugStyle$2$txt_Value1*GEOM*TEXT SET " + 
					bug.getText3() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Bugs$Gfx_Bug$Position_With_Infobar$Select_BugStyle$2$txt_Stat2*ACTIVE SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Bugs$Gfx_Bug$Position_With_Infobar$Select_BugStyle$2$txt_Stat2*GEOM*TEXT SET " + 
					bug.getText4() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Bugs$Gfx_Bug$Position_With_Infobar$Select_BugStyle$2$txt_Value2*ACTIVE SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Bugs$Gfx_Bug$Position_With_Infobar$Select_BugStyle$2$txt_Value2*GEOM*TEXT SET " + 
					bug.getText5() + "\0");
		}
		else if(bug.getText2() != null && bug.getText3() != null && bug.getText4() != null) {
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Bugs$Gfx_Bug$Position_With_Infobar$Select_BugStyle*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Bugs$Gfx_Bug$Position_With_Infobar$Select_BugStyle$2$txt_Stat1*ACTIVE SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Bugs$Gfx_Bug$Position_With_Infobar$Select_BugStyle$2$txt_Stat1*GEOM*TEXT SET " + 
					bug.getText2() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Bugs$Gfx_Bug$Position_With_Infobar$Select_BugStyle$2$txt_Value1*ACTIVE SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Bugs$Gfx_Bug$Position_With_Infobar$Select_BugStyle$2$txt_Value1*GEOM*TEXT SET " + 
					bug.getText3() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Bugs$Gfx_Bug$Position_With_Infobar$Select_BugStyle$2$txt_Stat2*ACTIVE SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Bugs$Gfx_Bug$Position_With_Infobar$Select_BugStyle$2$txt_Stat2*GEOM*TEXT SET " + 
					bug.getText4() + "\0");
		}
		else if(bug.getText2() != null && bug.getText3() != null) {
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Bugs$Gfx_Bug$Position_With_Infobar$Select_BugStyle*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Bugs$Gfx_Bug$Position_With_Infobar$Select_BugStyle$2$txt_Stat1*ACTIVE SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Bugs$Gfx_Bug$Position_With_Infobar$Select_BugStyle$2$txt_Stat1*GEOM*TEXT SET " + 
					bug.getText2() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Bugs$Gfx_Bug$Position_With_Infobar$Select_BugStyle$2$txt_Value1*ACTIVE SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Bugs$Gfx_Bug$Position_With_Infobar$Select_BugStyle$2$txt_Value1*GEOM*TEXT SET " + 
					bug.getText3() + "\0");
		}
		else if(bug.getText2() != null) {
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Bugs$Gfx_Bug$Position_With_Infobar$Select_BugStyle*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Bugs$Gfx_Bug$Position_With_Infobar$Select_BugStyle$2$txt_Stat1*ACTIVE SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Bugs$Gfx_Bug$Position_With_Infobar$Select_BugStyle$2$txt_Stat1*GEOM*TEXT SET " + 
					bug.getText2() + "\0");
		}
		else {
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_Bugs$Gfx_Bug$Position_With_Infobar$Select_BugStyle*FUNCTION*Omo*vis_con SET " + "0" + "\0");
		}
	}
	public void populatePointsTableMini(PrintWriter print_writer,String viz_scene,String which_type,String Category,List<LeagueTeam> points_table,List<Team> teams,
			Match match,String selectedbroadcaster) throws InterruptedException, IOException
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		} else {
			
			String cout ="";
			int row_id=0;
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Mini_Standings$TopLine$Header$txt_FirstName*GEOM*TEXT SET " + "STANDINGS - " + Category.toUpperCase() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Mini_Standings$SubLine$Standings$Rows*FUNCTION*Grid*num_row SET 6\0");

			for(LeagueTeam Pt : points_table) {
				row_id = row_id + 1;
				
				if(which_type.equalsIgnoreCase("highlight")) {
					if(Pt.getTeamName().equalsIgnoreCase(match.getHomeTeam().getTeamBadge()) || 
							Pt.getTeamName().equalsIgnoreCase(match.getAwayTeam().getTeamBadge())) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Mini_Standings$SubLine$Rows$" + row_id + "$StandingData$Select_Highlight"
								+ "*FUNCTION*Omo*vis_con SET " + "1" +"\0");
						
						cout = "Highlight";
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Mini_Standings$SubLine$Rows$" + row_id + "$StandingData$Select_Highlight"
								+ "*FUNCTION*Omo*vis_con SET " + "0" +"\0");
						
						cout = "Dehighlight";
					}
				}else if(which_type.equalsIgnoreCase("dehighlight")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Mini_Standings$SubLine$Rows$" + row_id + "$StandingData$Select_Highlight"
							+ "*FUNCTION*Omo*vis_con SET " + "0" +"\0");
					
					cout = "Dehighlight";
				}
				
				if(Pt.getQualifiedStatus().trim().equalsIgnoreCase("Q")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Mini_Standings$SubLine$Rows$" + row_id + "$Select_Highlight$" + cout + 
							"$PointDataAll$txt_Position*GEOM*TEXT SET " + "Q" + "\0");
				}else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Mini_Standings$SubLine$Rows$" + row_id + "$Select_Highlight$" + cout + 
							"$PointDataAll$txt_Position*GEOM*TEXT SET " + row_id + "\0");
				}
				
				for(Team team : teams) {
					if(team.getTeamBadge().equalsIgnoreCase(Pt.getTeamName())) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Mini_Standings$SubLine$Rows$" + row_id + "$Select_Highlight$" + cout + 
								"$Name$txt_Name*GEOM*TEXT SET " + team.getTeamName1() + "\0");
						break;
					}
				}
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Mini_Standings$SubLine$Rows$" + row_id + "$Select_Highlight$" + cout + 
						"$PointDataAll$PointData$txt_Played*GEOM*TEXT SET " + Pt.getPlayed() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Mini_Standings$SubLine$Rows$" + row_id + "$Select_Highlight$" + cout + 
						"$PointDataAll$PointData$txt_Won*GEOM*TEXT SET " + Pt.getWon() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Mini_Standings$SubLine$Rows$" + row_id + "$Select_Highlight$" + cout + 
						"$PointDataAll$PointData$txt_Points*GEOM*TEXT SET " + Pt.getGD() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Mini_Standings$SubLine$Rows$" + row_id + "$Select_Highlight$" + cout + 
						"$PointDataAll$PointData$txt_NRR*GEOM*TEXT SET " + Pt.getPoints() + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Mini_Standings$SubLine$Rows$" + row_id + "$Select_Highlight$" + cout 
						+ "$Select_Status*FUNCTION*Omo*vis_con SET " + "0" +"\0");
				
			}
		}
	}
	public void populatePointsTableStanding(PrintWriter print_writer,String viz_scene, String Category, List<LeagueTeam> points_table,List<LeagueTeam> new_points_table,List<Team> teams,
			Match match,String selectedbroadcaster) throws InterruptedException, IOException
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		} else {
			
			String cout ="";
			int row_id=0;
			
			for(int i=0;i<=new_points_table.size()-1;i++) {
				//System.out.println("OLD : " + points_table.get(i).getTeamName() +  " - " + i);
				for(int j=0;j<=points_table.size()-1;j++) {
					//System.out.println("NEW : " + new_points_table.get(j).getTeamName() +  " - " + j);
					if(points_table.get(j).getTeamName().equalsIgnoreCase(new_points_table.get(i).getTeamName())) {
						if(i>j) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Mini_Standings$SubLine$Rows$" + (i+1) + "$Select_Highlight$Highlight" 
									+ "$Select_Status*FUNCTION*Omo*vis_con SET " + "3" +"\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Mini_Standings$SubLine$Rows$" + (i+1) + "$Select_Highlight$Dehighlight" 
									+ "$Select_Status*FUNCTION*Omo*vis_con SET " + "3" +"\0");
						}else if(i<j) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Mini_Standings$SubLine$Rows$" + (i+1) + "$Select_Highlight$Highlight" 
									+ "$Select_Status*FUNCTION*Omo*vis_con SET " + "2" +"\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Mini_Standings$SubLine$Rows$" + (i+1) + "$Select_Highlight$Dehighlight" 
									+ "$Select_Status*FUNCTION*Omo*vis_con SET " + "2" +"\0");
						}else if(i==j) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Mini_Standings$SubLine$Rows$" + (i+1) + "$Select_Highlight$Highlight" 
									+ "$Select_Status*FUNCTION*Omo*vis_con SET " + "1" +"\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Mini_Standings$SubLine$Rows$" + (i+1) + "$Select_Highlight$Dehighlight" 
									+ "$Select_Status*FUNCTION*Omo*vis_con SET " + "1" +"\0");
						}
					}
				}
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Mini_Standings$TopLine$Header$txt_FirstName*GEOM*TEXT SET " + "AS IT STANDS - " + Category.toUpperCase() + "\0");

			for(LeagueTeam Pt : new_points_table) {
				row_id = row_id + 1;
				if(Pt.getTeamName().equalsIgnoreCase(match.getHomeTeam().getTeamBadge()) || 
						Pt.getTeamName().equalsIgnoreCase(match.getAwayTeam().getTeamBadge())) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Mini_Standings$SubLine$Rows$" + row_id + "$StandingData$Select_Highlight"
							+ "*FUNCTION*Omo*vis_con SET " + "1" +"\0");
					
					cout = "Highlight";
				}else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Mini_Standings$SubLine$Rows$" + row_id + "$StandingData$Select_Highlight"
							+ "*FUNCTION*Omo*vis_con SET " + "0" +"\0");
					
					cout = "Dehighlight";
				}
				
				if(Pt.getQualifiedStatus().trim().equalsIgnoreCase("Q")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Mini_Standings$SubLine$Rows$" + row_id + "$Select_Highlight$" + cout + 
							"$PointDataAll$txt_Position*GEOM*TEXT SET " + "Q" + "\0");
				}else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Mini_Standings$SubLine$Rows$" + row_id + "$Select_Highlight$" + cout + 
							"$PointDataAll$txt_Position*GEOM*TEXT SET " + row_id + "\0");
				}
				
				for(Team team : teams) {
					if(team.getTeamBadge().equalsIgnoreCase(Pt.getTeamName())) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Mini_Standings$SubLine$Rows$" + row_id + "$Select_Highlight$" + cout + 
								"$Name$txt_Name*GEOM*TEXT SET " + team.getTeamName1() + "\0");
						break;
					}
				}
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Mini_Standings$SubLine$Rows$" + row_id + "$Select_Highlight$" + cout + 
						"$PointDataAll$PointData$txt_Played*GEOM*TEXT SET " + Pt.getPlayed() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Mini_Standings$SubLine$Rows$" + row_id + "$Select_Highlight$" + cout + 
						"$PointDataAll$PointData$txt_Won*GEOM*TEXT SET " + Pt.getWon() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Mini_Standings$SubLine$Rows$" + row_id + "$Select_Highlight$" + cout + 
						"$PointDataAll$PointData$txt_Points*GEOM*TEXT SET " + Pt.getGD() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Mini_Standings$SubLine$Rows$" + row_id + "$Select_Highlight$" + cout + 
						"$PointDataAll$PointData$txt_NRR*GEOM*TEXT SET " + Pt.getPoints() + "\0");
			}
		}
	}
	
	public void populateMatchId(PrintWriter print_writer,String viz_scene, Match match, String session_selected_broadcaster,List<VariousText> vt) throws InterruptedException, IOException, SAXException
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Ident$Team1$TeamBadgeOut$Side1$img_Badge*TEXTURE*IMAGE SET " + logo_path + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Ident$Team2$TeamBadgeOut$Side1$img_Badge*TEXTURE*IMAGE SET " + logo_path + match.getAwayTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Ident$txt_Separator*GEOM*TEXT SET VS\0");
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Ident$InfoDataGrp$MatchNumberOut$Side1$txt_MatchNumber*GEOM*TEXT SET " + match.getMatchIdent() + "\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Ident$Footer$Side1$txt_Header*GEOM*TEXT SET " + match.getTournament() + "\0");
			
			for(VariousText vartext : vt) {
				if(vartext.getVariousType().equalsIgnoreCase("MatchIdentFooter") && vartext.getUseThis().toUpperCase().equalsIgnoreCase(KabaddiUtil.YES)) {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Ident$Footer$Info$Side1$txt_Info*GEOM*TEXT SET " + vartext.getVariousText() + "\0");
				}else if(vartext.getVariousType().equalsIgnoreCase("MatchIdentFooter") && vartext.getUseThis().toUpperCase().equalsIgnoreCase(KabaddiUtil.NO)) {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Ident$Footer$Info$Side1$txt_Info*GEOM*TEXT SET " + "LIVE FROM " + match.getVenueName().toUpperCase() + "\0");
				}
			}
		}
	}
	public void populatePlayOffTree(PrintWriter print_writer,String viz_scene,String Category, Match match, String session_selected_broadcaster,KabaddiService ks,int whichSide) throws InterruptedException, IOException, SAXException
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			
			String Date = "";
			
			Calendar cal = Calendar.getInstance();
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$Base_grp$Side" + whichSide + "$SelectBaseStyle*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Select_HeaderStyle*FUNCTION*Omo*vis_con SET 4\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$SubHeader$Side" + whichSide + "$Select_SubHead*FUNCTION*Omo*vis_con SET 4\0");
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$Select_Graphics*FUNCTION*Omo*vis_con SET 9\0");
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Style5$txt_Header1*GEOM*TEXT SET \0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Style5$txt_Header2*GEOM*TEXT SET " + "PLAYOFFS" + "\0");
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Style5$txt_SubHead1*GEOM*TEXT SET " + match.getTournament() + "\0");
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$SubHeader$Side" + whichSide + "$Style4$txt_SubHead*GEOM*TEXT SET " + Category.toUpperCase() + "\0");
			
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row3$Team1$"
					+ "Select_Highlight*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row3$Team2$"
					+ "Select_Highlight*FUNCTION*Omo*vis_con SET 1\0");
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row3$txt_MatchNumber"
					+ "*GEOM*TEXT SET FINAL\0");
			
			for(Fixture fix : KabaddiFunctions.processAllFixtures(ks)) {
				
				cal.clear();
				cal = Calendar.getInstance();
				
				if(fix.getCategory().equalsIgnoreCase(Category.toUpperCase()) && (fix.getMatchfilename().equalsIgnoreCase("MEN'S FINAL") || 
						fix.getMatchfilename().equalsIgnoreCase("WOMEN'S FINAL"))) {
					
					cal.add(Calendar.DATE, +1);
					Date =  new SimpleDateFormat("dd-MM-yyyy").format(cal.getTime());
					
					if(fix.getDate().equalsIgnoreCase(Date)) {
						print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row3$txt_Date"
								+ "*GEOM*TEXT SET TOMORROW\0");
					}else {
						cal.add(Calendar.DATE, -1);
						Date =  new SimpleDateFormat("dd-MM-yyyy").format(cal.getTime());
						if(fix.getDate().equalsIgnoreCase(Date)) {
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row3$txt_Date"
									+ "*GEOM*TEXT SET TODAY\0");
						}else {
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row3$txt_Date"
									+ "*GEOM*TEXT SET " + KabaddiFunctions.ordinal(Integer.valueOf(fix.getDate().split("-")[0].replaceFirst("^0", ""))) + " " + 
									Month.of(Integer.valueOf(fix.getDate().split("-")[1])) + "\0");
						}
					}
				}
				
				if(fix.getCategory().equalsIgnoreCase(Category.toUpperCase()) && fix.getMatchfilename().contains("SEMI-FINAL")) {
					
					if(fix.getMargin() != null && fix.getWinnerteam() != null) {
						
						if(fix.getMatchfilename().contains("1")) {
							
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row1$Team1$"
									+ "Select_Style*FUNCTION*Omo*vis_con SET 1\0");
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row1$Team2$"
									+ "Select_Style*FUNCTION*Omo*vis_con SET 1\0");
							
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row1$txt_MatchNumber"
									+ "*GEOM*TEXT SET SEMI-FINAL 1\0");
							
							cal.add(Calendar.DATE, +1);
							Date =  new SimpleDateFormat("dd-MM-yyyy").format(cal.getTime());
							
							System.out.println(fix.getDate() + " -= " + Date);
							if(fix.getDate().equalsIgnoreCase(Date)) {
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row1$txt_Date"
										+ "*GEOM*TEXT SET TOMORROW\0");
							}else {
								cal.add(Calendar.DATE, -1);
								Date =  new SimpleDateFormat("dd-MM-yyyy").format(cal.getTime());
								if(fix.getDate().equalsIgnoreCase(Date)) {
									print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row1$txt_Date"
											+ "*GEOM*TEXT SET TODAY\0");
								}else {
									print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row1$txt_Date"
											+ "*GEOM*TEXT SET " + KabaddiFunctions.ordinal(Integer.valueOf(fix.getDate().split("-")[0].replaceFirst("^0", ""))) + " " + 
											Month.of(Integer.valueOf(fix.getDate().split("-")[1])) + "\0");
								}
							}
							
							if(fix.getWinnerteam().equalsIgnoreCase(fix.getHome_Team().getTeamName1())) {
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row3$Team1$"
										+ "Select_Highlight$Highlight$txt_Teamname*GEOM*TEXT SET " + fix.getHome_Team().getTeamName1() + "\0");
//								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row3$Team2$"
//										+ "WithScore$Select_Highlight$Highlight$txt_Teamname*GEOM*TEXT SET " + fix.getAway_Team().getTeamName1() + "\0");
								
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row1$Team1$"
										+ "WithScore$Select_Highlight*FUNCTION*Omo*vis_con SET 1\0");
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row1$Team2$"
										+ "WithScore$Select_Highlight*FUNCTION*Omo*vis_con SET 0\0");
								
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row1$Team1$"
										+ "WithScore$Select_Highlight$Highlight$txt_Teamname*GEOM*TEXT SET " + fix.getHome_Team().getTeamName1() + "\0");
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row1$Team1$"
										+ "WithScore$Select_Highlight$Highlight$txt_Score*GEOM*TEXT SET " + fix.getMargin().split("-")[0] + "\0");
								
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row1$Team2$"
										+ "WithScore$Select_Highlight$Dehiglight$txt_Teamname*GEOM*TEXT SET " + fix.getAway_Team().getTeamName1() + "\0");
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row1$Team2$"
										+ "WithScore$Select_Highlight$Dehiglight$txt_Score*GEOM*TEXT SET " + fix.getMargin().split("-")[1] + "\0");
								
							}else if(fix.getWinnerteam().equalsIgnoreCase(fix.getAway_Team().getTeamName1())) {
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row3$Team1$"
										+ "Select_Highlight$Highlight$txt_Teamname*GEOM*TEXT SET " + fix.getAway_Team().getTeamName1() + "\0");
//								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row3$Team2$"
//										+ "WithScore$Select_Highlight$Highlight$txt_Teamname*GEOM*TEXT SET " + fix.getAway_Team().getTeamName1() + "\0");
								
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row1$Team2$"
										+ "WithScore$Select_Highlight*FUNCTION*Omo*vis_con SET 1\0");
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row1$Team1$"
										+ "WithScore$Select_Highlight*FUNCTION*Omo*vis_con SET 0\0");
								
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row1$Team2$"
										+ "WithScore$Select_Highlight$Highlight$txt_Teamname*GEOM*TEXT SET " + fix.getAway_Team().getTeamName1() + "\0");
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row1$Team2$"
										+ "WithScore$Select_Highlight$Highlight$txt_Score*GEOM*TEXT SET " + fix.getMargin().split("-")[1] + "\0");
								
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row1$Team1$"
										+ "WithScore$Select_Highlight$Dehiglight$txt_Teamname*GEOM*TEXT SET " + fix.getHome_Team().getTeamName1() + "\0");
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row1$Team1$"
										+ "WithScore$Select_Highlight$Dehiglight$txt_Score*GEOM*TEXT SET " + fix.getMargin().split("-")[0] + "\0");
							}
						}else {
							
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row2$Team1$"
									+ "Select_Style*FUNCTION*Omo*vis_con SET 1\0");
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row2$Team2$"
									+ "Select_Style*FUNCTION*Omo*vis_con SET 1\0");
							
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row2$txt_MatchNumber"
									+ "*GEOM*TEXT SET SEMI-FINAL 2\0");
							
							cal.add(Calendar.DATE, +1);
							Date =  new SimpleDateFormat("dd-MM-yyyy").format(cal.getTime());
							
							if(fix.getDate().equalsIgnoreCase(Date)) {
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row2$txt_Date"
										+ "*GEOM*TEXT SET TOMORROW\0");
							}else {
								cal.add(Calendar.DATE, -1);
								Date =  new SimpleDateFormat("dd-MM-yyyy").format(cal.getTime());
								if(fix.getDate().equalsIgnoreCase(Date)) {
									print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row2$txt_Date"
											+ "*GEOM*TEXT SET TODAY\0");
								}else {
									print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row2$txt_Date"
											+ "*GEOM*TEXT SET " + KabaddiFunctions.ordinal(Integer.valueOf(fix.getDate().split("-")[0].replaceFirst("^0", ""))) + " " + 
											Month.of(Integer.valueOf(fix.getDate().split("-")[1])) + "\0");
								}
							}
							
							if(fix.getWinnerteam().equalsIgnoreCase(fix.getHome_Team().getTeamName1())) {
//								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row3$Team1$"
//										+ "WithScore$Select_Highlight$Highlight$txt_Teamname*GEOM*TEXT SET " + fix.getHome_Team().getTeamName1() + "\0");
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row3$Team2$"
										+ "Select_Highlight$Highlight$txt_Teamname*GEOM*TEXT SET " + fix.getHome_Team().getTeamName1() + "\0");
								
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row2$Team1$"
										+ "WithScore$Select_Highlight*FUNCTION*Omo*vis_con SET 1\0");
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row2$Team2$"
										+ "WithScore$Select_Highlight*FUNCTION*Omo*vis_con SET 0\0");
								
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row2$Team1$"
										+ "WithScore$Select_Highlight$Highlight$txt_Teamname*GEOM*TEXT SET " + fix.getHome_Team().getTeamName1() + "\0");
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row2$Team1$"
										+ "WithScore$Select_Highlight$Highlight$txt_Score*GEOM*TEXT SET " + fix.getMargin().split("-")[0] + "\0");
								
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row2$Team2$"
										+ "WithScore$Select_Highlight$Dehiglight$txt_Teamname*GEOM*TEXT SET " + fix.getAway_Team().getTeamName1() + "\0");
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row2$Team2$"
										+ "WithScore$Select_Highlight$Dehiglight$txt_Score*GEOM*TEXT SET " + fix.getMargin().split("-")[1] + "\0");
								
							}else if(fix.getWinnerteam().equalsIgnoreCase(fix.getAway_Team().getTeamName1())) {
//								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row3$Team1$"
//										+ "WithScore$Select_Highlight$Highlight$txt_Teamname*GEOM*TEXT SET " + fix.getHome_Team().getTeamName1() + "\0");
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row3$Team2$"
										+ "Select_Highlight$Highlight$txt_Teamname*GEOM*TEXT SET " + fix.getAway_Team().getTeamName1() + "\0");
								
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row2$Team2$"
										+ "WithScore$Select_Highlight*FUNCTION*Omo*vis_con SET 1\0");
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row2$Team1$"
										+ "WithScore$Select_Highlight*FUNCTION*Omo*vis_con SET 0\0");
								
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row2$Team2$"
										+ "WithScore$Select_Highlight$Highlight$txt_Teamname*GEOM*TEXT SET " + fix.getAway_Team().getTeamName1() + "\0");
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row2$Team2$"
										+ "WithScore$Select_Highlight$Highlight$txt_Score*GEOM*TEXT SET " + fix.getMargin().split("-")[1] + "\0");
								
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row2$Team1$"
										+ "WithScore$Select_Highlight$Dehiglight$txt_Teamname*GEOM*TEXT SET " + fix.getHome_Team().getTeamName1() + "\0");
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row2$Team1$"
										+ "WithScore$Select_Highlight$Dehiglight$txt_Score*GEOM*TEXT SET " + fix.getMargin().split("-")[0] + "\0");
							}
						}
					}else {
						
						if(fix.getMatchfilename().contains("1")) {
							
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row1$Team1$"
									+ "Select_Style*FUNCTION*Omo*vis_con SET 0\0");
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row1$Team2$"
									+ "Select_Style*FUNCTION*Omo*vis_con SET 0\0");
							
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row1$txt_MatchNumber"
									+ "*GEOM*TEXT SET SEMI-FINAL 1\0");
							
							cal.add(Calendar.DATE, +1);
							Date =  new SimpleDateFormat("dd-MM-yyyy").format(cal.getTime());
							
							if(fix.getDate().equalsIgnoreCase(Date)) {
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row1$txt_Date"
										+ "*GEOM*TEXT SET TOMORROW\0");
							}else {
								cal.add(Calendar.DATE, -1);
								Date =  new SimpleDateFormat("dd-MM-yyyy").format(cal.getTime());
								if(fix.getDate().equalsIgnoreCase(Date)) {
									print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row1$txt_Date"
											+ "*GEOM*TEXT SET TODAY\0");
								}else {
									print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row1$txt_Date"
											+ "*GEOM*TEXT SET " + KabaddiFunctions.ordinal(Integer.valueOf(fix.getDate().split("-")[0].replaceFirst("^0", ""))) + " " + 
											Month.of(Integer.valueOf(fix.getDate().split("-")[1])) + "\0");
								}
							}
							
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row3$Team1$"
									+ "Select_Highlight$Highlight$txt_Teamname*GEOM*TEXT SET WINNER SEMI-FINAL 1\0");
							
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row1$Team1$"
									+ "WithoutScore$Select_Highlight$Dehiglight$txt_Teamname*GEOM*TEXT SET " + fix.getHome_Team().getTeamName1() + "\0");
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row1$Team2$"
									+ "WithoutScore$Select_Highlight$Dehiglight$txt_Teamname*GEOM*TEXT SET " + fix.getAway_Team().getTeamName1() + "\0");
							
						}else {
							
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row2$Team1$"
									+ "Select_Style*FUNCTION*Omo*vis_con SET 0\0");
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row2$Team2$"
									+ "Select_Style*FUNCTION*Omo*vis_con SET 0\0");
							
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row2$txt_MatchNumber"
									+ "*GEOM*TEXT SET SEMI-FINAL 2\0");
							
							cal.add(Calendar.DATE, +1);
							Date =  new SimpleDateFormat("dd-MM-yyyy").format(cal.getTime());
							
							if(fix.getDate().equalsIgnoreCase(Date)) {
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row2$txt_Date"
										+ "*GEOM*TEXT SET TOMORROW\0");
							}else {
								cal.add(Calendar.DATE, -1);
								Date =  new SimpleDateFormat("dd-MM-yyyy").format(cal.getTime());
								if(fix.getDate().equalsIgnoreCase(Date)) {
									print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row2$txt_Date"
											+ "*GEOM*TEXT SET TODAY\0");
								}else {
									print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row2$txt_Date"
											+ "*GEOM*TEXT SET " + KabaddiFunctions.ordinal(Integer.valueOf(fix.getDate().split("-")[0].replaceFirst("^0", ""))) + " " + 
											Month.of(Integer.valueOf(fix.getDate().split("-")[1])) + "\0");
								}
							}
							
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row3$Team2$"
									+ "Select_Highlight$Highlight$txt_Teamname*GEOM*TEXT SET WINNER SEMI-FINAL 2\0");
							
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row2$Team1$"
									+ "WithoutScore$Select_Highlight$Dehiglight$txt_Teamname*GEOM*TEXT SET " + fix.getHome_Team().getTeamName1() + "\0");
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$PlayOffTree$Row2$Team2$"
									+ "WithoutScore$Select_Highlight$Dehiglight$txt_Teamname*GEOM*TEXT SET " + fix.getAway_Team().getTeamName1() + "\0");
							
						}
					}
				}
			}
		}
	}
	public void populateFFScoreLine(PrintWriter print_writer,String viz_scene, Match match, String session_selected_broadcaster,List<VariousText> vt) throws InterruptedException, IOException, SAXException
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Ident$Team1$TeamBadgeOut$Side1$img_Badge*TEXTURE*IMAGE SET " + logo_path + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Ident$Team2$TeamBadgeOut$Side1$img_Badge*TEXTURE*IMAGE SET " + logo_path + match.getAwayTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Ident$txt_Separator*GEOM*TEXT SET " + match.getHomeTeamScore() + " - " + match.getAwayTeamScore() + "\0");
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Ident$InfoDataGrp$MatchNumberOut$Side1$txt_MatchNumber*GEOM*TEXT SET " + match.getMatchIdent() + "\0");
			
			for(VariousText vartext : vt) {
				if(vartext.getVariousType().equalsIgnoreCase("FFScoreLineFooter") && vartext.getUseThis().toUpperCase().equalsIgnoreCase(KabaddiUtil.YES)) {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Ident$Footer$Info$Side1$txt_Info*GEOM*TEXT SET " + vartext.getVariousText() + "\0");
				}else if(vartext.getVariousType().equalsIgnoreCase("FFScoreLineFooter") && vartext.getUseThis().toUpperCase().equalsIgnoreCase(KabaddiUtil.NO)) {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Ident$Footer$Info$Side1$txt_Info*GEOM*TEXT SET " + "LIVE FROM " + match.getVenueName().toUpperCase() + "\0");
				}
			}
			
			if(match.getClock().getMatchHalves().equalsIgnoreCase(KabaddiUtil.FIRST) || match.getClock().getMatchHalves().equalsIgnoreCase(KabaddiUtil.SECOND)) {
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Ident$Footer$Side1$txt_Header*GEOM*TEXT SET " + match.getClock().getMatchHalves().toUpperCase() + " HALF" + "\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("extra1")) {
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Ident$Footer$Side1$txt_Header*GEOM*TEXT SET " + "5-5 RAIDS" + "\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("extra2")) {
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Ident$Footer$Side1$txt_Header*GEOM*TEXT SET " + "GOLDEN RAID" + "\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("half") || match.getClock().getMatchHalves().equalsIgnoreCase("full")) {
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Ident$Footer$Side1$txt_Header*GEOM*TEXT SET " + match.getClock().getMatchHalves().toUpperCase() + " TIME" + "\0");
			}
		}
	}
	public void populateFFMatchPromo(PrintWriter print_writer,String viz_scene,String withOrWithoutTime, Fixture fixture, Match match, String session_selected_broadcaster, List<Ground> ground) 
			throws InterruptedException, IOException, SAXException
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			
			String Date = "";
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Ident$Team1$TeamBadgeOut$Side1$img_Badge*TEXTURE*IMAGE SET " + logo_path + fixture.getHome_Team().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Ident$Team2$TeamBadgeOut$Side1$img_Badge*TEXTURE*IMAGE SET " + logo_path + fixture.getAway_Team().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Ident$txt_Separator*GEOM*TEXT SET VS\0");
			
			if(fixture.getMatchfilename().contains("FINAL")){
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Ident$InfoDataGrp$MatchNumberOut$Side1$txt_MatchNumber*GEOM*TEXT SET " + fixture.getMatchfilename() + "\0");
			}else {
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Ident$InfoDataGrp$MatchNumberOut$Side1$txt_MatchNumber*GEOM*TEXT SET " + (fixture.getCategory().equalsIgnoreCase("MEN") ? 
						"MEN'S " : "WOMEN'S ") + (fixture.getMatchnumber() <= 30 ? "MATCH " + KabaddiFunctions.mapNumber(fixture.getMatchnumber()) : fixture.getMatchfilename()) + "\0");
			}
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Ident$Footer$Info$Side1$txt_Info*GEOM*TEXT SET " + "LIVE FROM " + 
					ground.get(fixture.getVenue()-1).getFullname() + "\0");
			
			Calendar cal = Calendar.getInstance();
			cal.add(Calendar.DATE, +1);
			Date =  new SimpleDateFormat("dd-MM-yyyy").format(cal.getTime());
			if(fixture.getDate().equalsIgnoreCase(Date)) {
				if(withOrWithoutTime.equalsIgnoreCase("WITHOUT_TIME")) {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Ident$Footer$Side1$txt_Header*GEOM*TEXT SET " + "TOMORROW" + "\0");
				}else if(withOrWithoutTime.equalsIgnoreCase("WITH_TIME")){
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Ident$Footer$Side1$txt_Header*GEOM*TEXT SET " + "TOMORROW AT " + fixture.getTime() + "\0");
				}
			}else {
				cal.add(Calendar.DATE, -1);
				Date =  new SimpleDateFormat("dd-MM-yyyy").format(cal.getTime());
				if(fixture.getDate().equalsIgnoreCase(Date)) {
					if(withOrWithoutTime.equalsIgnoreCase("WITHOUT_TIME")) {
						print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Ident$Footer$Side1$txt_Header*GEOM*TEXT SET " + "COMING UP NEXT" + "\0");
					}else if(withOrWithoutTime.equalsIgnoreCase("WITH_TIME")){
						print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Ident$Footer$Side1$txt_Header*GEOM*TEXT SET " + "COMING UP AT " + fixture.getTime() + "\0");
					}
				}else {
					if(withOrWithoutTime.equalsIgnoreCase("WITHOUT_TIME")) {
						print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Ident$Footer$Side1$txt_Header*GEOM*TEXT SET " + 
								KabaddiFunctions.ordinal(Integer.valueOf(fixture.getDate().split("-")[0].replaceFirst("0", ""))) + " " + 
								Month.of(Integer.valueOf(fixture.getDate().split("-")[1])) + "\0");
					}else if(withOrWithoutTime.equalsIgnoreCase("WITH_TIME")){
						print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Ident$Footer$Side1$txt_Header*GEOM*TEXT SET " + 
								KabaddiFunctions.ordinal(Integer.valueOf(fixture.getDate().split("-")[0].replaceFirst("0", ""))) + " " + 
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
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_LeaderBoard$TopGrp$Side" + whichSide + 
							"$" + (i+1) + "$txt_Rank*GEOM*TEXT SET " + (i+1) + " \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_LeaderBoard$TopGrp$Side" + whichSide + 
							"$" + (i+1) + "$txt_Value*GEOM*TEXT SET " + playerInfo.getRaiderStat().get(i).getRaidPoints()+" PTS" + " \0");
					for(Player plyr : kabaddiService.getAllPlayer()) {
						if(Integer.parseInt(plyr.getPlayerAPIId()) == playerInfo.getRaiderStat().get(i).getRaiderId()) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_LeaderBoard$TopGrp$Side" + whichSide + 
									"$" + (i+1) + "$txt_Name*GEOM*TEXT SET " + plyr.getTicker_name() + " \0");
							for(Team tm : kabaddiService.getTeams()) {
								if(tm.getTeamId() == plyr.getTeamId()) {
									team = tm;
									break;
								}
							}
							if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_LeaderBoard$TopGrp$Side" + whichSide + 
										"$" + (i+1) + "$img_Player*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() + "\\\\" + plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
							} else {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_LeaderBoard$TopGrp$Side" + whichSide + 
										"$" + (i+1) + "$img_Player*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge()  + "\\\\" + 
										plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION+ " \0");
							}
							break;
						}
					}
				}
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_LeaderBoard$SubLine$Side" + whichSide + 
						 "$txt_Info*GEOM*TEXT SET " + "TODAY"+" - "+ "TOP RAIDERS" + " \0");
				break;
			case "DEFENDER":
				team = null;
				for(int i=0; i<3; i++) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_LeaderBoard$TopGrp$Side" + whichSide + 
							"$" + (i+1) + "$txt_Rank*GEOM*TEXT SET " + (i+1) + " \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_LeaderBoard$TopGrp$Side" + whichSide + 
							"$" + (i+1) + "$txt_Value*GEOM*TEXT SET " + playerInfo.getDefenderStat().get(i).getTacklePoints()+" PTS" + " \0");
					
					for(Player plyr : kabaddiService.getAllPlayer()) {
						if(Integer.parseInt(plyr.getPlayerAPIId()) == playerInfo.getDefenderStat().get(i).getDefenderId()) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_LeaderBoard$TopGrp$Side" + whichSide + 
									"$" + (i+1) + "$txt_Name*GEOM*TEXT SET " + plyr.getFirstname() + " \0");
							for(Team tm : kabaddiService.getTeams()) {
								if(tm.getTeamId() == plyr.getTeamId()) {
									team = tm;
									break;
								}
							}
							if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_LeaderBoard$TopGrp$Side" + whichSide + 
										"$" + (i+1) + "$img_Player*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() + "\\\\" + plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
							} else {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_LeaderBoard$TopGrp$Side" + whichSide + 
										"$" + (i+1) + "$img_Player*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge()  + "\\\\" + 
										plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION+ " \0");
							}
							break;
						}
					}
				}
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_LeaderBoard$SubLine$Side" + whichSide + 
						 "$txt_Info*GEOM*TEXT SET " + "TODAY"+" - "+ "TOP DEFENDERS" + " \0");
				break;
			}
		}
	}
	public void populateLtLeaderBoard(PrintWriter print_writer,List<PlayerPreMatchData> playerPreMatchData,String viz_scene, String whichType, Match match, KabaddiService kabaddiService, Configurations config, int whichSide) {
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			int row =0;
			//List<PlayerPreMatchData> playerPreMatchDataList =  KabaddiFunctions.getPlayerPreMatchData(match, kabaddiService);
			List<PlayerPreMatchData> pastAndCurrData = KabaddiFunctions.getPastAndCurrentMatchData(playerPreMatchData, match, kabaddiService);
			
			Team team = null;
			switch(whichType.toUpperCase()) {
			case "RAIDER":
				team = null;
				Collections.sort(pastAndCurrData, new KabaddiFunctions.raidPointComparator());
				for(PlayerPreMatchData data : pastAndCurrData) {
					row = row + 1;
					if(row <= 3) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_LeaderBoard$TopGrp$Side" + whichSide + "$" + row + "$txt_Rank*GEOM*TEXT SET " + row + " \0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_LeaderBoard$TopGrp$Side" + whichSide + "$" + row + "$txt_Name*GEOM*TEXT SET " + 
								data.getPlayer().getTicker_name() + " \0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_LeaderBoard$TopGrp$Side" + whichSide + "$" + row + "$txt_Value*GEOM*TEXT SET " + 
								data.getTotalRaidPoints() +" PTS"+ " \0");
						
						for(Team tm : kabaddiService.getTeams()) {
							if(Integer.valueOf(tm.getTeamApiId()) == data.getTeamId()) {
								team = tm;
								break;
							}
						}
						
						if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_LeaderBoard$TopGrp$Side" + whichSide + "$" + row + "$img_Player*TEXTURE*IMAGE SET " 
									+ photo_path + team.getTeamBadge() + "\\\\" + data.getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
						} else {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_LeaderBoard$TopGrp$Side" + whichSide + "$" + row + "$img_Player*TEXTURE*IMAGE SET " 
									+ "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge()  + "\\\\" + data.getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
						}
					}
				}
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_LeaderBoard$SubLine$Side" + whichSide + 
						 "$txt_Info*GEOM*TEXT SET " + match.getTournament()+" - "+ "TOP RAIDERS" + " \0");
				break;
			case "DEFENDER":
				team = null;
				row = 0;
				Collections.sort(pastAndCurrData, new KabaddiFunctions.tacklePointComparator());
				for(PlayerPreMatchData data : pastAndCurrData) {
					row = row + 1;
					if(row <= 3) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_LeaderBoard$TopGrp$Side" + whichSide + "$" + row + "$txt_Rank*GEOM*TEXT SET " + row + " \0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_LeaderBoard$TopGrp$Side" + whichSide + "$" + row + "$txt_Name*GEOM*TEXT SET " 
								+ data.getPlayer().getTicker_name() + " \0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_LeaderBoard$TopGrp$Side" + whichSide + "$" + row + "$txt_Value*GEOM*TEXT SET " 
								+ data.getTotalTacklePoints() +" PTS" + " \0");
						
						for(Team tm : kabaddiService.getTeams()) {
							if(Integer.valueOf(tm.getTeamApiId()) == data.getTeamId()) {
								team = tm;
								break;
							}
						}
						
						if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_LeaderBoard$TopGrp$Side" + whichSide + "$" + row + "$img_Player*TEXTURE*IMAGE SET " 
									+ photo_path + team.getTeamBadge() + "\\\\" + data.getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
						} else {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_LeaderBoard$TopGrp$Side" + whichSide + "$" + row + "$img_Player*TEXTURE*IMAGE SET " 
									+ "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge()  + "\\\\" + data.getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION+ " \0");
						}
					}
				}
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_LeaderBoard$SubLine$Side" + whichSide + 
						 "$txt_Info*GEOM*TEXT SET " + match.getTournament()+" - "+ "TOP DEFENDERS" + " \0");
				break;
			case "ALL_ROUNDER":
				team = null;
				row = 0;
				Collections.sort(pastAndCurrData, new KabaddiFunctions.TotalPointComparator());
				for(PlayerPreMatchData data : pastAndCurrData) {
					row = row + 1;
					if(row <= 3) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_LeaderBoard$TopGrp$Side" + whichSide + "$" + row + "$txt_Rank*GEOM*TEXT SET " + row + " \0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_LeaderBoard$TopGrp$Side" + whichSide + "$" + row + "$txt_Name*GEOM*TEXT SET " 
								+ data.getPlayer().getTicker_name() + " \0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_LeaderBoard$TopGrp$Side" + whichSide + "$" + row + "$txt_Value*GEOM*TEXT SET " 
								+ data.getTotalPoints() +" PTS" + " \0");
						
						for(Team tm : kabaddiService.getTeams()) {
							if(Integer.valueOf(tm.getTeamApiId()) == data.getTeamId()) {
								team = tm;
								break;
							}
						}
						
						if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_LeaderBoard$TopGrp$Side" + whichSide + "$" + row + "$img_Player*TEXTURE*IMAGE SET " 
									+ photo_path + team.getTeamBadge() + "\\\\" + data.getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
						} else {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_LeaderBoard$TopGrp$Side" + whichSide + "$" + row + "$img_Player*TEXTURE*IMAGE SET " 
									+ "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge()  + "\\\\" + data.getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION+ " \0");
						}
					}
				}
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_LeaderBoard$SubLine$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " 
						+ match.getTournament()+" - "+ "TOP ALL ROUNDER" + " \0");
				break;
			}
		}
	}
	public void populatePointsTable(PrintWriter print_writer, String viz_scene, String which_type, String Category, List<LeagueTeam> pointsTable, Match match, KabaddiService kabaddiService,int whichSide) {
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			String cont = "";
			int omo = 0;
			int row = 0;
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$Base_grp$Side" + whichSide + "$SelectBaseStyle*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Select_HeaderStyle*FUNCTION*Omo*vis_con SET 4\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$SubHeader$Side" + whichSide + "$Select_SubHead*FUNCTION*Omo*vis_con SET 4\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$Select_Graphics*FUNCTION*Omo*vis_con SET 4\0");
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Style5$txt_Header1*GEOM*TEXT SET \0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Style5$txt_Header2*GEOM*TEXT SET " + "STANDINGS" + "\0");
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Style5$txt_SubHead1*GEOM*TEXT SET " + match.getTournament() + "\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$SubHeader$Side" + whichSide + "$Style4$txt_SubHead*GEOM*TEXT SET " + Category.toUpperCase() + "\0");
			
			for(LeagueTeam table : pointsTable) {
				row++;
				
				if(which_type.equalsIgnoreCase("highlight")) {
					if(table.getTeamName().equalsIgnoreCase(match.getHomeTeam().getTeamBadge()) || table.getTeamName().equalsIgnoreCase(match.getAwayTeam().getTeamBadge())){
						cont = "$Highlight";
						omo = 2;
					}else {
						cont = "$Dehiglight";
						omo = 1;
					}
				}
				else if(which_type.equalsIgnoreCase("dehighlight")) {
					cont = "$Dehiglight";
					omo = 1;
				}
				
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$Standings$Row" + row + "$Select_Highlight"
						+ "*FUNCTION*Omo*vis_con SET " + omo + "\0");
				
				if(table.getQualifiedStatus().trim().equalsIgnoreCase("Q")) {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$Standings$Row" + row  + cont + "$txt_Position*GEOM*TEXT SET " + "Q" + "\0");
				}else {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$Standings$Row" + row + cont + "$txt_Position*GEOM*TEXT SET " + row + "\0");
				}
				
				for(Team tm : kabaddiService.getTeams()) {
					if(tm.getTeamBadge().equalsIgnoreCase(table.getTeamName())) {
						print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$Standings$Row" + row + cont + "$txt_Name*GEOM*TEXT SET " + tm.getTeamName1() + "\0");
					}
				}
				
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$Standings$Row"+row+cont+"$txt_Played*GEOM*TEXT SET " + table.getPlayed() + "\0");
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$Standings$Row"+row+cont+"$txt_Won*GEOM*TEXT SET " + table.getWon() + "\0");
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$Standings$Row"+row+cont+"$txt_Lost*GEOM*TEXT SET " + table.getLost() + "\0");
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$Standings$Row"+row+cont+"$txt_Tie*GEOM*TEXT SET " + table.getDrawn() + "\0");
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$Standings$Row"+row+cont+"$txt_SD*GEOM*TEXT SET " + table.getGD() + "\0");
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$Standings$Row"+row+cont+"$txt_Points*GEOM*TEXT SET " + table.getPoints() + "\0");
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
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Full_Frame$Main$Header$Side1$Select_Header_Type*FUNCTION*Omo*vis_con SET " + "4" + "\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Full_Frame$Main$AllGraphics$Side1$Select_GraphicsType*FUNCTION*Omo*vis_con SET " + "3" + "\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Full_Frame$Main$Footer$Side1$Select_FooterType*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Full_Frame$Main$Sponsor$Side1$Select_Sponsor*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Full_Frame$Main$Header$Side1$Select_Header_Type$HeaderType4$txt_SubHead"
					+ "*GEOM*TEXT SET " + "TODAY" + "\0");
			switch(whichType.toUpperCase()) {
			case "RAIDER":
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Full_Frame$Main$Header$Side1$Select_Header_Type$HeaderType4$txt_HeaderText1"
						+ "*GEOM*TEXT SET " + "TOP RAIDERS" + "\0");
				for(int i=0; i<3; i++) {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Full_Frame$Main$AllGraphics$Side1$Select_GraphicsType$gfx_LeaderBoard$Grp"+(i+1)+"$StatsAll$Row1$txt_Stat"
							+ "*GEOM*TEXT SET " + "RAID POINTS" + "\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Full_Frame$Main$AllGraphics$Side1$Select_GraphicsType$gfx_LeaderBoard$Grp"+(i+1)+"$StatsAll$Row2$txt_Stat"
							+ "*GEOM*TEXT SET " + "RAID SR" + "\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Full_Frame$Main$AllGraphics$Side1$Select_GraphicsType$gfx_LeaderBoard$Grp"+(i+1)+"$txt_Rank"
							+ "*GEOM*TEXT SET " + (i+1) + "\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Full_Frame$Main$AllGraphics$Side1$Select_GraphicsType$gfx_LeaderBoard$Grp"+(i+1)+"$StatsAll$Row1$txt_Value"
							+ "*GEOM*TEXT SET " +playerInfo.getRaiderStat().get(i).getRaidPoints() + "\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Full_Frame$Main$AllGraphics$Side1$Select_GraphicsType$gfx_LeaderBoard$Grp"+(i+1)+"$StatsAll$Row2$txt_Value"
							+ "*GEOM*TEXT SET " + playerInfo.getRaiderStat().get(i).getRaidSR() + "\0");
					for(Player plyr : kabaddiService.getAllPlayer()) {
						if(Integer.parseInt(plyr.getPlayerAPIId()) == playerInfo.getRaiderStat().get(i).getRaiderId()) {
							if(plyr.getSurname() != null) {
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Full_Frame$Main$AllGraphics$Side1$Select_GraphicsType$gfx_LeaderBoard$Grp"+(i+1)+"$txt_FirstName"
										+ "*GEOM*TEXT SET " + plyr.getFirstname() + "\0");
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Full_Frame$Main$AllGraphics$Side1$Select_GraphicsType$gfx_LeaderBoard$Grp"+(i+1)+"$txt_LastName"
										+ "*GEOM*TEXT SET " +plyr.getSurname() + "\0");
							}else {
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Full_Frame$Main$AllGraphics$Side1$Select_GraphicsType$gfx_LeaderBoard$Grp"+(i+1)+"$txt_FirstName"
										+ "*GEOM*TEXT SET " + "" + "\0");
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Full_Frame$Main$AllGraphics$Side1$Select_GraphicsType$gfx_LeaderBoard$Grp"+(i+1)+"$txt_LastName"
										+ "*GEOM*TEXT SET " + plyr.getFirstname() + "\0");
							}
							for(Team tm : kabaddiService.getTeams()) {
								if(tm.getTeamId() == plyr.getTeamId()) {
									team = tm;
									break;
								}
							}
							if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Full_Frame$Main$AllGraphics$Side1$Select_GraphicsType$gfx_LeaderBoard$Grp"+(i+1)+"$img_Player"
										+ "*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() + "\\\\" +plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
							} else {
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Full_Frame$Main$AllGraphics$Side1$Select_GraphicsType$gfx_LeaderBoard$Grp"+(i+1)+"$img_Player"
										+ "*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge()  + "\\\\" + 
										plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
							}
							break;
						}
					}
				}
				break;
			case "DEFENDER":
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Full_Frame$Main$Header$Side1$Select_Header_Type$HeaderType4$txt_HeaderText1"
						+ "*GEOM*TEXT SET " + "TOP DEFENDERS" + "\0");
				for(int i=0; i<3; i++) {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Full_Frame$Main$AllGraphics$Side1$Select_GraphicsType$gfx_LeaderBoard$Grp"+(i+1)+"$StatsAll$Row1$txt_Stat"
							+ "*GEOM*TEXT SET " + "TACKLE POINTS" + "\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Full_Frame$Main$AllGraphics$Side1$Select_GraphicsType$gfx_LeaderBoard$Grp"+(i+1)+"$StatsAll$Row2$txt_Stat"
							+ "*GEOM*TEXT SET " + "TACKLE SR" + "\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Full_Frame$Main$AllGraphics$Side1$Select_GraphicsType$gfx_LeaderBoard$Grp"+(i+1)+"$txt_Rank"
							+ "*GEOM*TEXT SET " + (i+1) + "\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Full_Frame$Main$AllGraphics$Side1$Select_GraphicsType$gfx_LeaderBoard$Grp"+(i+1)+"$StatsAll$Row1$txt_Value"
							+ "*GEOM*TEXT SET " + playerInfo.getDefenderStat().get(i).getTacklePoints() + "\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Full_Frame$Main$AllGraphics$Side1$Select_GraphicsType$gfx_LeaderBoard$Grp"+(i+1)+"$StatsAll$Row2$txt_Value"
							+ "*GEOM*TEXT SET " + playerInfo.getDefenderStat().get(i).getTackleSR() + "\0");
					for(Player plyr : kabaddiService.getAllPlayer()) {
						if(Integer.parseInt(plyr.getPlayerAPIId()) == playerInfo.getDefenderStat().get(i).getDefenderId()) {
							if(plyr.getSurname() != null) {
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Full_Frame$Main$AllGraphics$Side1$Select_GraphicsType$gfx_LeaderBoard$Grp"+(i+1)+"$txt_FirstName"
										+ "*GEOM*TEXT SET " + plyr.getFirstname() + "\0");
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Full_Frame$Main$AllGraphics$Side1$Select_GraphicsType$gfx_LeaderBoard$Grp"+(i+1)+"$txt_LastName"
										+ "*GEOM*TEXT SET " + plyr.getSurname() + "\0");
							}else {
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Full_Frame$Main$AllGraphics$Side1$Select_GraphicsType$gfx_LeaderBoard$Grp"+(i+1)+"$txt_FirstName"
										+ "*GEOM*TEXT SET " + "" + "\0");
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Full_Frame$Main$AllGraphics$Side1$Select_GraphicsType$gfx_LeaderBoard$Grp"+(i+1)+"$txt_LastName"
										+ "*GEOM*TEXT SET " + plyr.getFirstname() + "\0");
							}
							for(Team tm : kabaddiService.getTeams()) {
								if(tm.getTeamId() == plyr.getTeamId()) {
									team = tm;
									break;
								}
							}
							if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Full_Frame$Main$AllGraphics$Side1$Select_GraphicsType$gfx_LeaderBoard$Grp"+(i+1)+"$img_Player"
										+ "*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() + "\\\\" + plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
							} else {
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Full_Frame$Main$AllGraphics$Side1$Select_GraphicsType$gfx_LeaderBoard$Grp"+(i+1)+"$img_Player"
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
	public void populateLeaderBoard(PrintWriter print_writer,List<PlayerPreMatchData> playerPreMatchData,String viz_scene, String whichType,int whichSide, Match match, KabaddiService kabaddiService, Configurations config) throws InterruptedException {
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			int row = 0;
			//List<PlayerPreMatchData> playerPreMatchDataList =  KabaddiFunctions.getPlayerPreMatchData(match, kabaddiService);
			List<PlayerPreMatchData> pastAndCurrData = KabaddiFunctions.getPastAndCurrentMatchData(playerPreMatchData, match, kabaddiService);
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$Base_grp$Side" + whichSide + "$SelectBaseStyle*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Select_HeaderStyle*FUNCTION*Omo*vis_con SET 4\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$SubHeader$Side" + whichSide + "$Select_SubHead*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$Select_Graphics*FUNCTION*Omo*vis_con SET 5\0");
			
			Team team = null;
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Style5$txt_Header1*GEOM*TEXT SET \0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Style5$txt_SubHead1*GEOM*TEXT SET " + 
					match.getTournament().toUpperCase() + "\0");
			
			switch(whichType.toUpperCase()) {
			case "RAIDER":
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Style5$txt_Header2*GEOM*TEXT SET TOP RAIDERS\0");
				
				Collections.sort(pastAndCurrData, new KabaddiFunctions.raidPointComparator());
				
				for(PlayerPreMatchData data : pastAndCurrData) {
					row = row + 1;
					if(row <= 3) {
						
						print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$txt_Rank*GEOM*TEXT SET " + row + "\0");
						print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$Row1$txt_Stat"
								+ "*GEOM*TEXT SET RAID POINTS\0");
						print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$Row2$txt_Stat"
								+ "*GEOM*TEXT SET RAID SR\0");
						
						if(data.getPlayer().getSurname() != null) {
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$txt_FirstName"
									+ "*GEOM*TEXT SET " + data.getPlayer().getFirstname() + "\0");
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$txt_LastName"
									+ "*GEOM*TEXT SET " + data.getPlayer().getSurname() + "\0");
						}else {
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$txt_FirstName"
									+ "*GEOM*TEXT SET \0");
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$txt_LastName"
									+ "*GEOM*TEXT SET " + data.getPlayer().getFirstname() + "\0");
						}
						team = kabaddiService.getTeams().stream().filter(tms -> Integer.valueOf(tms.getTeamApiId()) == data.getTeamId()).findAny().orElse(null);
						
						if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$img_Player*TEXTURE*IMAGE SET " 
									+ photo_path + team.getTeamBadge() + "\\\\" + data.getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
						} else {
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$img_Player*TEXTURE*IMAGE SET " 
									+ "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge()  + "\\\\" + data.getPlayer().getPhoto() + 
									KabaddiUtil.PNG_EXTENSION+ " \0");
						}
						
						print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$Row1$txt_Value"
								+ "*GEOM*TEXT SET " + data.getTotalRaidPoints() + "\0");
					
						if(data.getTotalRaids() > 0) {
							double sr_val = (((double)data.getTotalRaidPoints() / (double)data.getTotalRaids()) * 100);
							
							if(sr_val > 0) {
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$Row2$txt_Value"
										+ "*GEOM*TEXT SET " + (int)sr_val + "\0");
							}else {
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$Row2$txt_Value"
										+ "*GEOM*TEXT SET -\0");
							}
						}else {
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$Row2$txt_Value"
									+ "*GEOM*TEXT SET -\0");
						}
					}
				}
				break;
			case "DEFENDER":
				team = null;
				row = 0;
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Style5$txt_Header2*GEOM*TEXT SET TOP DEFENDERS\0");
				
				Collections.sort(pastAndCurrData, new KabaddiFunctions.tacklePointComparator());
				for(PlayerPreMatchData data : pastAndCurrData) {
					row = row + 1;
					if(row <= 3) {
						print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$txt_Rank*GEOM*TEXT SET " + row + "\0");
						print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$Row1$txt_Stat"
								+ "*GEOM*TEXT SET TACKLE POINTS\0");
						print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$Row2$txt_Stat"
								+ "*GEOM*TEXT SET TACKLE SR\0");
						
						if(data.getPlayer().getSurname() != null) {
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$txt_FirstName"
									+ "*GEOM*TEXT SET " + data.getPlayer().getFirstname() + "\0");
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$txt_LastName"
									+ "*GEOM*TEXT SET " + data.getPlayer().getSurname() + "\0");
						}else {
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$txt_FirstName"
									+ "*GEOM*TEXT SET \0");
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$txt_LastName"
									+ "*GEOM*TEXT SET " +data.getPlayer().getFirstname() + "\0");
						}
						
						team = kabaddiService.getTeams().stream().filter(tms -> Integer.valueOf(tms.getTeamApiId()) == data.getTeamId()).findAny().orElse(null);
						
						if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$img_Player*TEXTURE*IMAGE SET " 
									+ photo_path + team.getTeamBadge() + "\\\\" + data.getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
						} else {
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$img_Player*TEXTURE*IMAGE SET " 
									+ "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge()  + "\\\\" + data.getPlayer().getPhoto() + 
									KabaddiUtil.PNG_EXTENSION+ " \0");
						}
						
						print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$Row1$txt_Value"
								+ "*GEOM*TEXT SET " + data.getTotalTacklePoints() + "\0");
						
						if(data.getTotalTackles() > 0) {
							double sr_val = (((double)data.getTotalTacklePoints() / (double)data.getTotalTackles()) * 100);
							
							if(sr_val > 0) {
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$Row2$txt_Value"
										+ "*GEOM*TEXT SET " + (int)sr_val + "\0");
							}else {
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$Row2$txt_Value*GEOM*TEXT SET -\0");
							}
						}else {
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$Row2$txt_Value*GEOM*TEXT SET -\0");
						}
					}
				}
				break;
			case "ALL_ROUNDER":
				team = null;
				row = 0;
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Style5$txt_Header2*GEOM*TEXT SET TOP ALL ROUNDER\0");
				
				Collections.sort(pastAndCurrData, new KabaddiFunctions.TotalPointComparator());
				for(PlayerPreMatchData data : pastAndCurrData) {
					row = row + 1;
					
					if(row <= 3) {
						print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$txt_Rank*GEOM*TEXT SET " + row + "\0");
						print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$Row1$txt_Stat"
								+ "*GEOM*TEXT SET RAID POINTS\0");
						print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$Row2$txt_Stat"
								+ "*GEOM*TEXT SET TACKLE POINTS\0");
						
						if(data.getPlayer().getSurname() != null) {
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$txt_FirstName"
									+ "*GEOM*TEXT SET " + data.getPlayer().getFirstname() + "\0");
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$txt_LastName"
									+ "*GEOM*TEXT SET " + data.getPlayer().getSurname() + "\0");
						}else {
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$txt_FirstName"
									+ "*GEOM*TEXT SET \0");
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$txt_LastName"
									+ "*GEOM*TEXT SET " +data.getPlayer().getFirstname() + "\0");
						}
						
						team = kabaddiService.getTeams().stream().filter(tms -> Integer.valueOf(tms.getTeamApiId()) == data.getTeamId()).findAny().orElse(null);
						
						if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$img_Player*TEXTURE*IMAGE SET " 
									+ photo_path + team.getTeamBadge() + "\\\\" + data.getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
						} else {
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$img_Player*TEXTURE*IMAGE SET " 
									+ "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge()  + "\\\\" + data.getPlayer().getPhoto() + 
									KabaddiUtil.PNG_EXTENSION+ " \0");
						}
						
						print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$Row1$txt_Value"
								+ "*GEOM*TEXT SET " + data.getTotalRaidPoints() + "\0");
						print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$LeaderBoard$Grp" + row + "$Highlight$Row2$txt_Value"
								+ "*GEOM*TEXT SET " + data.getTotalTacklePoints() + "\0");
					}
				}
				break;
			}
		}
	}
	public void populateFFMatchStats(PrintWriter print_writer,String viz_scene,int whichSide, Match match, Configurations config) throws InterruptedException, IOException, SAXException
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$Base_grp$Side" + whichSide + "$SelectBaseStyle*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Select_HeaderStyle*FUNCTION*Omo*vis_con SET 3\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$SubHeader$Side" + whichSide + "$Select_SubHead*FUNCTION*Omo*vis_con SET 2\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$Select_Graphics*FUNCTION*Omo*vis_con SET 3\0");
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Style4$Left$txt_Header1*GEOM*TEXT SET " + 
					match.getHomeTeam().getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Style4$Left$txt_Header2*GEOM*TEXT SET " + 
					match.getHomeTeam().getTeamName3() + "\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Style4$Left$img_Badge*TEXTURE*IMAGE SET " + 
					logo_path + match.getHomeTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Style4$Right$txt_Header1*GEOM*TEXT SET " + 
					match.getAwayTeam().getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Style4$Right$txt_Header2*GEOM*TEXT SET " + 
					match.getAwayTeam().getTeamName3() + "\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Style4$Right$img_Badge*TEXTURE*IMAGE SET " + 
					logo_path + match.getAwayTeam().getTeamBadge() + "\0");
			
			if(match.getClock().getMatchHalves().equalsIgnoreCase(KabaddiUtil.FIRST)) {
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$SubHeader$Side" + whichSide + "$Style2$txt_SubHead*GEOM*TEXT SET " + "1st HALF" + "\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase(KabaddiUtil.SECOND)) {
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$SubHeader$Side" + whichSide + "$Style2$txt_SubHead*GEOM*TEXT SET " + "2nd HALF" + "\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("extra1")) {
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$SubHeader$Side" + whichSide + "$Style2$txt_SubHead*GEOM*TEXT SET " + "5-5 RAIDS" + "\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("extra2")) {
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$SubHeader$Side" + whichSide + "$Style2$txt_SubHead*GEOM*TEXT SET " + "GOLDEN RAID" + "\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("half")) {
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$SubHeader$Side" + whichSide + "$Style2$txt_SubHead*GEOM*TEXT SET " + "HALF TIME" + "\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("full")) {
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$SubHeader$Side" + whichSide + "$Style2$txt_SubHead*GEOM*TEXT SET " + "FULL TIME" + "\0");
			}
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$GlobalStats$Score$txt_Score1*GEOM*TEXT SET " + 
					match.getHomeTeamScore() + "\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$GlobalStats$Score$txt_Score2*GEOM*TEXT SET " + 
					match.getAwayTeamScore() + "\0");
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$GlobalStats$Team$Row1$Select_Highlight*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$GlobalStats$Team$Row2$Select_Highlight*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$GlobalStats$Team$Row3$Select_Highlight*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$GlobalStats$Team$Row4$Select_Highlight*FUNCTION*Omo*vis_con SET 1\0");
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$GlobalStats$Team$Row1$Highlight$txt_StatHead*GEOM*TEXT SET RAID POINTS\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$GlobalStats$Team$Row2$Highlight$txt_StatHead*GEOM*TEXT SET TACKLE POINTS\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$GlobalStats$Team$Row3$Highlight$txt_StatHead*GEOM*TEXT SET EXTRAS\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$GlobalStats$Team$Row4$Highlight$txt_StatHead*GEOM*TEXT SET ALL OUT POINTS\0");
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$GlobalStats$Team$Row1$Highlight$txt_StatValue1*GEOM*TEXT SET " + 
					match.getApi_Match().getHomeTeamStats().getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$GlobalStats$Team$Row2$Highlight$txt_StatValue1*GEOM*TEXT SET " + 
					match.getApi_Match().getHomeTeamStats().getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$GlobalStats$Team$Row3$Highlight$txt_StatValue1*GEOM*TEXT SET " + 
					match.getApi_Match().getHomeTeamStats().getPoints().get(0).getExtra_points() + "\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$GlobalStats$Team$Row4$Highlight$txt_StatValue1*GEOM*TEXT SET " + 
					match.getApi_Match().getHomeTeamStats().getPoints().get(0).getAll_out_points() + "\0");
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$GlobalStats$Team$Row1$Highlight$txt_StatValue2*GEOM*TEXT SET " + 
					match.getApi_Match().getAwayTeamStats().getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$GlobalStats$Team$Row2$Highlight$txt_StatValue2*GEOM*TEXT SET " + 
					match.getApi_Match().getAwayTeamStats().getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$GlobalStats$Team$Row3$Highlight$txt_StatValue2*GEOM*TEXT SET " + 
					match.getApi_Match().getAwayTeamStats().getPoints().get(0).getExtra_points() + "\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$GlobalStats$Team$Row4$Highlight$txt_StatValue2*GEOM*TEXT SET " + 
					match.getApi_Match().getAwayTeamStats().getPoints().get(0).getAll_out_points() + "\0");	
		}
	}
	public void populateFFOrderOfPlay(PrintWriter print_writer,String viz_scene,String whichDay, String which_type,String whichHeader, List<Fixture> fixtures,int whichSide, Match match, Configurations config) throws InterruptedException, IOException, SAXException
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			Calendar cal = Calendar.getInstance();
			int row=0,omo=0;
			String cout = "",date="";
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$Base_grp$Side" + whichSide + "$SelectBaseStyle*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Select_HeaderStyle*FUNCTION*Omo*vis_con SET 4\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$SubHeader$Side" + whichSide + "$Select_SubHead*FUNCTION*Omo*vis_con SET 4\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$Select_Graphics*FUNCTION*Omo*vis_con SET 8\0");
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Style5$txt_Header1*GEOM*TEXT SET \0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Style5$txt_Header2*GEOM*TEXT SET " 
					+ whichHeader.replace("_", " ").toUpperCase() + "\0");
			
			switch(whichDay.toUpperCase()) {
			case "TODAY":
				cal.add(Calendar.DATE, 0);
				break;
			case "TOMORROW":
				cal.add(Calendar.DATE, +1);
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Style5$txt_SubHead1*GEOM*TEXT SET " + 
						whichDay.toUpperCase() + "\0");
				break;
			case "DAY_AFTER_TOMORROW":
				cal.add(Calendar.DATE, +2);
				date = new SimpleDateFormat("dd-MM-yyyy").format(cal.getTime());
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Style5$txt_SubHead1*GEOM*TEXT SET " + 
						KabaddiFunctions.ordinal(Integer.valueOf(date.split("-")[0])) + " " + Month.of(Integer.valueOf(date.split("-")[1])) + "\0");
				break;
			}
			
			for(Fixture fix : fixtures) {
				if(fix.getDate().equalsIgnoreCase(new SimpleDateFormat("dd-MM-yyyy").format(cal.getTime()))) {
					row = row + 1;
					
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$OrderOfPlay$Select_RowNumber*FUNCTION*Grid*num_row SET " + 
							row + "\0");
					
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$OrderOfPlay$Row" + row + "$MatchNumber$txt_MatchNumber*GEOM*TEXT SET " + 
							(fix.getMatchnumber() <= 30 ? "MATCH " + KabaddiFunctions.mapNumber(fix.getMatchnumber()) : fix.getMatchfilename()) + "\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$SubHeader$Side" + whichSide + "$Style4$txt_SubHead*GEOM*TEXT SET " + fix.getCategory() + "\0");
					
					switch(whichDay.toUpperCase()) {
					case "TODAY":
						print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Style5$txt_SubHead1*GEOM*TEXT SET " + 
								KabaddiFunctions.checkWhichDay(fix.getDate(), fixtures.get(0).getDate()) + "\0");
						break;
					}
					
					if(which_type.equalsIgnoreCase("highlight")) {
						if(match.getMatchFileName().replace(".json", "").equalsIgnoreCase(fix.getMatchfilename())) {
							omo = 1;
							cout = "$Highlight";
						}else {
							omo = 0;
							cout = "$Dehiglight";
						}
					}
					else if(which_type.equalsIgnoreCase("dehighlight")) {
						omo = 0;
						cout = "$Dehiglight";
					}
					
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$OrderOfPlay$Row" + row + "$Select_Highlight"
							+ "*FUNCTION*Omo*vis_con SET " + omo + "\0");
					
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$OrderOfPlay$Row" + row + cout + "$txt_Teamname1*GEOM*TEXT SET " + 
							fix.getHome_Team().getTeamName1() + "\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$OrderOfPlay$Row" + row + cout + "$txt_Teamname2*GEOM*TEXT SET " + 
							fix.getAway_Team().getTeamName1() + "\0");
					
					if(fix.getMargin() != null) {
						print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$OrderOfPlay$Row" + row + cout + "$txt_Separator*GEOM*TEXT SET " + 
								fix.getMargin() + "\0");
						print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$OrderOfPlay$Row" + row + "$txt_Info*GEOM*TEXT SET \0");
					}else {
						print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$OrderOfPlay$Row" + row + cout + "$txt_Separator*GEOM*TEXT SET v\0");
						if(fix.getWinnerteam() != null) {
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$OrderOfPlay$Row" + row + "$txt_Info*GEOM*TEXT SET " + 
									fix.getWinnerteam() + "\0");
						}else {
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$OrderOfPlay$Row" + row + "$txt_Info*GEOM*TEXT SET " + 
									"AT " + fix.getTime() + "\0");
						}
					}
				}
			}
		}
	}
	public void populateFFFullPLayerSquad(PrintWriter print_writer,String viz_scene,int teamId, KabaddiService kabaddiservice,int whichSide, Match match, Configurations config) throws InterruptedException, IOException, SAXException
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			Team team = kabaddiservice.getTeams().stream().filter(tms -> tms.getTeamId() == teamId).findAny().orElse(null);
			int row=0;
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$Base_grp$Side" + whichSide + "$SelectBaseStyle*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Select_HeaderStyle*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$SubHeader$Side" + whichSide + "$Select_SubHead*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$Select_Graphics*FUNCTION*Omo*vis_con SET 7\0");
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Style1$txt_Header1*GEOM*TEXT SET " + team.getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Style1$txt_Header2*GEOM*TEXT SET " + team.getTeamName3() + "\0");
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Style1$txt_SubHead1*GEOM*TEXT SET \0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Style1$txt_SubHead2*GEOM*TEXT SET SQUAD\0");
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Style1$img_Badge*TEXTURE*IMAGE SET "+ logo_path + team.getTeamBadge() + "\0");
			
			for(Player plyr : kabaddiservice.getAllPlayer()) {
				if(plyr.getTeamId() == teamId) {
					row = row + 1;
					
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$Squad$Row" + row + "*ACTIVE SET 1\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$Squad$Row" + row + "$SelectCaptainType*FUNCTION*Omo*vis_con SET 0\0");
					
					if(plyr.getRole() != null) {
						print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$Squad$Row" + row + "$Role$txt_Number*GEOM*TEXT SET " 
								+ plyr.getRole().toUpperCase() + "\0");
					}else {
						print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$Squad$Row" + row + "$Role$txt_Number*GEOM*TEXT SET \0");
					}
					
					if(plyr.getSurname() != null) {
						print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$Squad$Row" + row + "$txt_FirstName*GEOM*TEXT SET " + plyr.getFirstname() + "\0");
						print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$Squad$Row" + row + "$txt_LastName*GEOM*TEXT SET " + plyr.getSurname()  + "\0");
						
						print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$Squad$Row" + row + "$txt_FirstName*ACTIVE SET 1\0");
					}else {
						print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$Squad$Row" + row + "$txt_FirstName*ACTIVE SET 0\0");
						print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$Squad$Row" + row + "$txt_LastName*GEOM*TEXT SET " + plyr.getFirstname()  + "\0");
					}
				}
			}
			
			for(int i=row+1;i<=18;i++) {
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$Squad$Row" + i + "*ACTIVE SET 0\0");
			}
		}
	}
	public void populateFFTeams(PrintWriter print_writer,String viz_scene, String catogary, int whichSide, List<Team> teams, Match match, Configurations config) throws InterruptedException, IOException, SAXException
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			
			int row_id = 0;
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$Base_grp$Side" + whichSide + "$SelectBaseStyle*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Select_HeaderStyle*FUNCTION*Omo*vis_con SET 4\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$SubHeader$Side" + whichSide + "$Select_SubHead*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$Select_Graphics*FUNCTION*Omo*vis_con SET 6\0");
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Style5$txt_Header1*GEOM*TEXT SET \0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Style5$txt_Header2*GEOM*TEXT SET " + "TEAMS" + "\0");
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + whichSide + "$Style5$txt_SubHead1*GEOM*TEXT SET " + match.getTournament() + "\0");
			
			for(Team team : teams) {
				if(team.getCategory().equalsIgnoreCase(catogary)) {
					row_id = row_id + 1;
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + whichSide + "$Teams$Grp" + row_id + "$img_Logo*TEXTURE*IMAGE SET "
							+ logo_path + team.getTeamBadge() + "\0");
				}
			}
		}
	}
	public void populateFFDoubleTeams(PrintWriter print_writer,String viz_scene, int WhichSide, Match match, Configurations config) throws InterruptedException, IOException, SAXException
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			int row_id= 0;
			int sub_id = 0;
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$Base_grp$Side" + WhichSide + "$SelectBaseStyle*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Select_HeaderStyle*FUNCTION*Omo*vis_con SET 2\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$SubHeader$Side" + WhichSide + "$Select_SubHead*FUNCTION*Omo*vis_con SET 3\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Select_Graphics*FUNCTION*Omo*vis_con SET 1\0");
			
			//HOME
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style3$Left$txt_Header1*GEOM*TEXT SET " + 
					match.getHomeTeam().getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style3$Left$txt_Header2*GEOM*TEXT SET " + 
					match.getHomeTeam().getTeamName3() + "\0");
			
			if(match.getHomeTeam().getTeamCoach() != null) {
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style3$Left$txt_SubHead1*GEOM*TEXT SET COACH:\0");
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style3$Left$txt_SubHead2*GEOM*TEXT SET " + match.getHomeTeam().getTeamCoach() + "\0");
			}else {
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style3$Left$txt_SubHead1*GEOM*TEXT SET \0");
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style3$Left$txt_SubHead2*GEOM*TEXT SET \0");
			}
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style3$Left$img_Badge*TEXTURE*IMAGE SET "+ logo_path + 
					match.getHomeTeam().getTeamBadge() + "\0");
			
			//AWAY
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style3$Right$txt_Header1*GEOM*TEXT SET " + 
					match.getAwayTeam().getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style3$Right$txt_Header2*GEOM*TEXT SET " + 
					match.getAwayTeam().getTeamName3() + "\0");
			
			if(match.getAwayTeam().getTeamCoach() != null) {
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style3$Right$txt_SubHead1*GEOM*TEXT SET COACH:\0");
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style3$Right$txt_SubHead2*GEOM*TEXT SET " + match.getAwayTeam().getTeamCoach() + "\0");
			}else {
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style3$Right$txt_SubHead1*GEOM*TEXT SET \0");
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style3$Right$txt_SubHead2*GEOM*TEXT SET \0");
			}
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style3$Right$img_Badge*TEXTURE*IMAGE SET "+ logo_path + 
					match.getAwayTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$SubHeader$Side" + WhichSide + "$Style3$1$txt_SubHead*GEOM*TEXT SET " + "STARTING 7" + "\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$SubHeader$Side" + WhichSide + "$Style3$2$txt_SubHead*GEOM*TEXT SET " + "STARTING 7" + "\0");
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team1$AllPlayers*FUNCTION*Grid*num_row SET " 
					+ match.getHomeSquad().size() + "\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team2$AllPlayers*FUNCTION*Grid*num_row SET " 
					+ match.getAwaySquad().size() + "\0");
			
			for(Player player : match.getHomeSquad()) {	 
				row_id = row_id + 1;
			
				if(player.getSurname() != null) {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team1$AllPlayers$Row" + row_id + 
							"$txt_FirstName*GEOM*TEXT SET " + player.getFirstname() + "\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team1$AllPlayers$Row" + row_id + 
							"$txt_LastName*GEOM*TEXT SET " + player.getSurname() + "\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team1$AllPlayers$Row" + row_id + 
							"$txt_FirstName*ACTIVE SET 1\0");
				}else {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team1$AllPlayers$Row" + row_id + 
							"$txt_FirstName*ACTIVE SET 0\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team1$AllPlayers$Row" + row_id + 
							"$txt_LastName*GEOM*TEXT SET " + player.getFirstname() + "\0");
				}
				
				if(player.getCaptain().equalsIgnoreCase(KabaddiUtil.CAPTAIN)) {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team1$AllPlayers$Row" + row_id + 
							"$SelectCaptainType*FUNCTION*Omo*vis_con SET 1\0");
				}else {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team1$AllPlayers$Row" + row_id + 
							"$SelectCaptainType*FUNCTION*Omo*vis_con SET 0\0");
				}
				
				if(player.getRole() != null) {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team1$AllPlayers$Row" + row_id + 
							"$Role$txt_Number*GEOM*TEXT SET " + player.getRole().toUpperCase() + "\0");
				}else {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team1$AllPlayers$Row" + row_id + 
							"$Role$txt_Number*GEOM*TEXT SET \0");
				}
			}
			
			for(Player subsplayer : match.getAwaySquad()) {
				sub_id = sub_id + 1;
				if(subsplayer.getSurname() != null) {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team2$AllPlayers$Row" + sub_id + 
							"$txt_FirstName*GEOM*TEXT SET " + subsplayer.getFirstname() + "\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team2$AllPlayers$Row" + sub_id + 
							"$txt_LastName*GEOM*TEXT SET " + subsplayer.getSurname() + "\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team2$AllPlayers$Row" + sub_id + 
							"$txt_FirstName*ACTIVE SET 1\0");
				}else {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team2$AllPlayers$Row" + sub_id + 
							"$txt_FirstName*ACTIVE SET 0\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team2$AllPlayers$Row" + sub_id + 
							"$txt_LastName*GEOM*TEXT SET " + subsplayer.getFirstname() + "\0");
				}
				
				if(subsplayer.getCaptain().equalsIgnoreCase(KabaddiUtil.CAPTAIN)) {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team2$AllPlayers$Row" + sub_id + 
							"$SelectCaptainType*FUNCTION*Omo*vis_con SET 1\0");
				}else {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team2$AllPlayers$Row" + sub_id + 
							"$SelectCaptainType*FUNCTION*Omo*vis_con SET 0\0");
				}
				
				if(subsplayer.getRole() != null) {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team2$AllPlayers$Row" + sub_id + 
							"$Role$txt_Number*GEOM*TEXT SET " + subsplayer.getRole().toUpperCase() + "\0");
				}else {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team2$AllPlayers$Row" + sub_id + 
							"$Role$txt_Number*GEOM*TEXT SET \0");
				}
			}
		}
	}
	public void populateFFPlayerProfile(PrintWriter print_writer,List<PlayerPreMatchData> playerPreMatchData,String viz_scene, int playerId, String MatchType, String RoleType, Match match, 
			Configurations config, int WhichSide, KabaddiService kabaddiservice) throws InterruptedException, IOException, SAXException
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			
			Player player = kabaddiservice.getAllPlayer().stream().filter(plyrs -> plyrs.getPlayerId() == playerId).findAny().orElse(null);
			Team team = kabaddiservice.getTeams().stream().filter(tms -> tms.getTeamId() == player.getTeamId()).findAny().orElse(null);
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$Base_grp$Side" + WhichSide + "$SelectBaseStyle*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Select_HeaderStyle*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$SubHeader$Side" + WhichSide + "$Select_SubHead*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Select_Graphics*FUNCTION*Omo*vis_con SET 2\0");
			
			if(player.getSurname() != null) {
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style2$txt_Header1*GEOM*TEXT SET " + player.getFirstname() + "\0");
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style2$txt_Header2*GEOM*TEXT SET " + player.getSurname() + "\0");
			}else {
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style2$txt_Header1*GEOM*TEXT SET \0");
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style2$txt_Header2*GEOM*TEXT SET " + player.getFirstname() + "\0");
			}
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style2$img_Badge*TEXTURE*IMAGE SET "+ logo_path + team.getTeamBadge() + "\0");
			
			
			if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Image$img_Badge*TEXTURE*IMAGE SET " + photo_path 
						+ team.getTeamBadge() + "\\\\" + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
			} else {
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Image$img_Badge*TEXTURE*IMAGE SET " + "\\\\" + 
						config.getIpAddress() + local_photo_path + team.getTeamBadge() + "\\\\" + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
			}
			
			
			switch (MatchType.toUpperCase()) {
			case "MATCH":
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style2$txt_SubHead1*GEOM*TEXT SET \0");
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style2$txt_SubHead2*GEOM*TEXT SET TONIGHT\0");
				
				switch(RoleType.toUpperCase()) {
				case "RAIDER":
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$AllStats*FUNCTION*Grid*num_row SET 3\0");
					
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row1$Highlight$txt_StatHead*GEOM*TEXT SET RAIDS\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row2$Highlight$txt_StatHead*GEOM*TEXT SET RAID POINTS\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row3$Highlight$txt_StatHead*GEOM*TEXT SET RAID SR\0");
					
					for(PlayerStats plyrStat : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
						if(plyrStat.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row1$Highlight$txt_StatValue*GEOM*TEXT SET " 
									+ plyrStat.getRaids().get(0).getTotalRaids() + "\0");
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row2$Highlight$txt_StatValue*GEOM*TEXT SET " 
									+ plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
							
							if(plyrStat.getRaids().get(0).getTotalRaids() > 0) {
								double sr_val = (((double)plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() / 
										(double)plyrStat.getRaids().get(0).getTotalRaids()) * 100);
								System.out.println(sr_val);
								
								if(sr_val > 0) {
									print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row3$Highlight$txt_StatValue*GEOM*TEXT SET "
											+ (int)sr_val +"\0");
								}else {
									print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row3$Highlight$txt_StatValue*GEOM*TEXT SET -\0");
								}
							}else {
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row3$Highlight$txt_StatValue*GEOM*TEXT SET -\0");
							}
						}
					}
					break;
				case "DEFENDER":
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$AllStats*FUNCTION*Grid*num_row SET 3\0");
					
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row1$Highlight$txt_StatHead*GEOM*TEXT SET TACKLES\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row2$Highlight$txt_StatHead*GEOM*TEXT SET TACKLE POINTS\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row3$Highlight$txt_StatHead*GEOM*TEXT SET TACKLE SR\0");
					
					for(PlayerStats plyrStat : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
						if(plyrStat.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row1$Highlight$txt_StatValue*GEOM*TEXT SET " 
									+ plyrStat.getTackles().get(0).getTotalTackles() + "\0");
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row2$Highlight$txt_StatValue*GEOM*TEXT SET " 
									+ plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
							
							if(plyrStat.getTackles().get(0).getTotalTackles() > 0) {
								double sr_val = (((double)plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() / 
										(double)plyrStat.getTackles().get(0).getTotalTackles()) * 100);
								
								if(sr_val > 0) {
									print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row3$Highlight$txt_StatValue*GEOM*TEXT SET "
											+ (int)sr_val + "\0");
								}else {
									print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row3$Highlight$txt_StatValue*GEOM*TEXT SET -\0");
								}
							}else {
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row3$Highlight$txt_StatValue*GEOM*TEXT SET -\0");
							}
						}
					}
					break;
				case "ALL-ROUNDER":
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$AllStats*FUNCTION*Grid*num_row SET 4\0");
					
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row1$Highlight$txt_StatHead*GEOM*TEXT SET RAIDS\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row2$Highlight$txt_StatHead*GEOM*TEXT SET RAID POINTS\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row3$Highlight$txt_StatHead*GEOM*TEXT SET TACKLE\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row4$Highlight$txt_StatHead*GEOM*TEXT SET TACKLE POINTS\0");
					
					for(PlayerStats plyrStat : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
						if(plyrStat.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row1$Highlight$txt_StatValue*GEOM*TEXT SET " 
									+ plyrStat.getRaids().get(0).getTotalRaids() + "\0");
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row2$Highlight$txt_StatValue*GEOM*TEXT SET " 
									+  plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row3$Highlight$txt_StatValue*GEOM*TEXT SET "
									+ plyrStat.getTackles().get(0).getTotalTackles() + "\0");
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row4$Highlight$txt_StatValue*GEOM*TEXT SET "
									+ plyrStat.getTackles().get(0).getTotalTackles() + "\0");
						}
					}
					break;
				}
				
				break;
			case "TOURNAMENT":
				List<PlayerPreMatchData> pastAndCurrData = KabaddiFunctions.getPastAndCurrentMatchData(playerPreMatchData, match, kabaddiservice);
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style2$txt_SubHead1*GEOM*TEXT SET \0");
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style2$txt_SubHead2*GEOM*TEXT SET " + 
						match.getTournament() + "\0");
				switch(RoleType.toUpperCase()) {
				case "RAIDER":
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$AllStats*FUNCTION*Grid*num_row SET 4\0");
					
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row1$Highlight$txt_StatHead*GEOM*TEXT SET MATCHES\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row2$Highlight$txt_StatHead*GEOM*TEXT SET RAID POINTS\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row3$Highlight$txt_StatHead*GEOM*TEXT SET AVG RAID POINTS\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row4$Highlight$txt_StatHead*GEOM*TEXT SET SUPER 10s\0");
					
					for(PlayerPreMatchData pmdata : pastAndCurrData) {
						if(pmdata.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row1$Highlight$txt_StatValue*GEOM*TEXT SET " 
									+  pmdata.getMatches() + "\0");
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row2$Highlight$txt_StatValue*GEOM*TEXT SET " 
									+  pmdata.getTotalRaidPoints() + "\0");
							
							if(pmdata.getMatches()>0) {
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row3$Highlight$txt_StatValue*GEOM*TEXT SET "
										+ pmdata.getTotalRaidPoints()/pmdata.getMatches() + "\0");
							}else {
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row3$Highlight$txt_StatValue*GEOM*TEXT SET -\0");
							}
							if(pmdata.getSuperTen() > 0) {
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row4$Highlight$txt_StatValue*GEOM*TEXT SET "
										+ pmdata.getSuperTen() + "\0");
							}else {
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row4$Highlight$txt_StatValue*GEOM*TEXT SET -\0");
							}
						}
					}
					break;
				case "DEFENDER":
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$AllStats*FUNCTION*Grid*num_row SET 4\0");
					
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row1$Highlight$txt_StatHead*GEOM*TEXT SET MATCHES\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row2$Highlight$txt_StatHead*GEOM*TEXT SET TACKLE POINTS\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row3$Highlight$txt_StatHead*GEOM*TEXT SET AVG TACKLE POINTS\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row4$Highlight$txt_StatHead*GEOM*TEXT SET HIGH-5s\0");
					
					for(PlayerPreMatchData pmdata : pastAndCurrData) {
						if(pmdata.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row1$Highlight$txt_StatValue*GEOM*TEXT SET " 
									+  pmdata.getMatches() + "\0");
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row2$Highlight$txt_StatValue*GEOM*TEXT SET " 
									+  pmdata.getTotalTacklePoints() + "\0");
							
							if(pmdata.getMatches()>0) {
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row3$Highlight$txt_StatValue*GEOM*TEXT SET "
										+ pmdata.getTotalTacklePoints()/pmdata.getMatches() + "\0");
							}else {
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row3$Highlight$txt_StatValue*GEOM*TEXT SET -\0");
							}
							if(pmdata.getHighFive() > 0) {
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row4$Highlight$txt_StatValue*GEOM*TEXT SET "
										+ pmdata.getHighFive() + "\0");
							}else {
								print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row4$Highlight$txt_StatValue*GEOM*TEXT SET -\0");
							}
						}
					}
					break;
				case "ALL-ROUNDER":
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$AllStats*FUNCTION*Grid*num_row SET 3\0");
					
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row1$Highlight$txt_StatHead*GEOM*TEXT SET MATCHES\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row2$Highlight$txt_StatHead*GEOM*TEXT SET RAID POINTS\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row3$Highlight$txt_StatHead*GEOM*TEXT SET TACKLE POINTS\0");
					
					for(PlayerPreMatchData pmdata : pastAndCurrData) {
						if(pmdata.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row1$Highlight$txt_StatValue*GEOM*TEXT SET " 
									+  pmdata.getMatches() + "\0");
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row2$Highlight$txt_StatValue*GEOM*TEXT SET " 
									+  pmdata.getTotalRaidPoints() + "\0");
							print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Profile$Team$Row3$Highlight$txt_StatValue*GEOM*TEXT SET " 
									+  pmdata.getTotalTacklePoints() + "\0");
						}
					}
					break;
				}
				break;
			}
		}
	}
	public void populateFFTeamLineUp(PrintWriter print_writer,String viz_scene, String WhichImageType, Match match, Configurations config, int WhichSide, 
			KabaddiService kabaddiservice) throws InterruptedException, IOException, SAXException
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			int row_id=0;
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$Base_grp$Side" + WhichSide + "$SelectBaseStyle*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Select_HeaderStyle*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$SubHeader$Side" + WhichSide + "$Select_SubHead*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Select_Graphics*FUNCTION*Omo*vis_con SET 0\0");
			
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style2$txt_Header1*GEOM*TEXT SET " + LineUp_Team.getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style2$txt_Header2*GEOM*TEXT SET " + LineUp_Team.getTeamName3() + "\0");
			
			if(LineUp_Team.getTeamCoach() != null) {
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style2$txt_SubHead1*GEOM*TEXT SET COACH:\0");
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style2$txt_SubHead2*GEOM*TEXT SET " + LineUp_Team.getTeamCoach() + "\0");
			}else {
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style2$txt_SubHead1*GEOM*TEXT SET \0");
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style2$txt_SubHead2*GEOM*TEXT SET \0");
			}
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style2$img_Badge*TEXTURE*IMAGE SET "+ logo_path + 
					LineUp_Team.getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Badge$img_Badge*TEXTURE*IMAGE SET "+ logo_path + 
					LineUp_Team.getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$SubHeader$Side" + WhichSide + "$Style1$txt_SubHead*GEOM*TEXT SET " + "STARTING 7" + "\0");
			
			for(Player player : Playing_Seven) {	 
				row_id = row_id + 1;
			
				if(player.getSurname() != null) {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Team$AllPlayers$Row" + row_id + 
							"$txt_FirstName*GEOM*TEXT SET " + player.getFirstname() + "\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Team$AllPlayers$Row" + row_id + 
							"$txt_LastName*GEOM*TEXT SET " + player.getSurname() + "\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Team$AllPlayers$Row" + row_id + 
							"$txt_FirstName*ACTIVE SET 1\0");
				}else {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Team$AllPlayers$Row" + row_id + 
							"$txt_FirstName*ACTIVE SET 0\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Team$AllPlayers$Row" + row_id + 
							"$txt_LastName*GEOM*TEXT SET " + player.getFirstname() + "\0");
				}
				
				if(player.getCaptain().equalsIgnoreCase(KabaddiUtil.CAPTAIN)) {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Team$AllPlayers$Row" + row_id + 
							"$SelectCaptainType*FUNCTION*Omo*vis_con SET 1\0");
				}else {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Team$AllPlayers$Row" + row_id + 
							"$SelectCaptainType*FUNCTION*Omo*vis_con SET 0\0");
				}
				
				if(player.getRole() != null) {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Team$AllPlayers$Row" + row_id + 
							"$Role$txt_Number*GEOM*TEXT SET " + player.getRole().toUpperCase() + "\0");
				}else {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Team$AllPlayers$Row" + row_id + 
							"$Role$txt_Number*GEOM*TEXT SET \0");
				}
			}
		}
	}
	
	public void populateFFTactical(PrintWriter print_writer,String viz_scene, Match match, Configurations config, int WhichSide, 
			KabaddiService kabaddiservice) throws InterruptedException, IOException, SAXException
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			int row_id=0;
			
			print_writer.println("-1 RENDERER*TREE*$gfx_Taxtical$AllGraphics$InfoDataGrp$Side" + WhichSide + "$txt_TeamFirstName*GEOM*TEXT SET " + LineUp_Team.getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*TREE*$gfx_Taxtical$AllGraphics$InfoDataGrp$Side" + WhichSide + "$txt_TeamLastName*GEOM*TEXT SET " + LineUp_Team.getTeamName3() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$gfx_Taxtical$AllGraphics$HeaderAllOut$Side" + WhichSide + "$img_TeamBadge*TEXTURE*IMAGE SET " + logo_path 
					+ LineUp_Team.getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$gfx_Taxtical$StartAnimation$LogoGrp$MainBaseOut$img_Badge*TEXTURE*IMAGE SET " + logo_path + LineUp_Team.getTeamBadge() + "\0");
			
			for(Player player : Playing_Seven) {	 
				row_id = row_id + 1;
			
				print_writer.println("-1 RENDERER*TREE*$gfx_Taxtical$AllGraphics$AllPlayerOut$Side" + WhichSide + "$PlayerGrp" + row_id + "$txt_Number*GEOM*TEXT SET " + player.getJersey_number() + "\0");
				print_writer.println("-1 RENDERER*TREE*$gfx_Taxtical$AllGraphics$AllPlayerOut$Side" + WhichSide + "$PlayerGrp" + row_id + "$txt_Name*GEOM*TEXT SET " + player.getTicker_name() + "\0");
				
				if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
					print_writer.println("-1 RENDERER*TREE*$gfx_Taxtical$AllGraphics$AllPlayerOut$Side" + WhichSide + "$PlayerGrp" + row_id + "$img_PlayerShadow*TEXTURE*IMAGE SET " 
							+ photo_path + LineUp_Team.getTeamBadge() + "\\\\" + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + "\0");
					print_writer.println("-1 RENDERER*TREE*$gfx_Taxtical$AllGraphics$AllPlayerOut$Side" + WhichSide + "$PlayerGrp" + row_id + "$img_Player*TEXTURE*IMAGE SET " 
							+ photo_path + LineUp_Team.getTeamBadge() + "\\\\" + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + "\0");
				} else {
					print_writer.println("-1 RENDERER*TREE*$gfx_Taxtical$AllGraphics$AllPlayerOut$Side" + WhichSide + "$PlayerGrp" + row_id + "$img_PlayerShadow*TEXTURE*IMAGE SET " 
							+ "\\\\" + config.getIpAddress() + local_photo_path + LineUp_Team.getTeamBadge() + "\\\\" + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + "\0");
					print_writer.println("-1 RENDERER*TREE*$gfx_Taxtical$AllGraphics$AllPlayerOut$Side" + WhichSide + "$PlayerGrp" + row_id + "$img_Player*TEXTURE*IMAGE SET " 
							+ "\\\\" + config.getIpAddress() + local_photo_path + LineUp_Team.getTeamBadge() + "\\\\" + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + "\0");
				}
			}
		}
	}
	
	public void populateFFSubstitutes(PrintWriter print_writer,String viz_scene, Match match, Configurations config, int WhichSide, KabaddiService kabaddiservice) {
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			int row_id= 0;
			int sub_id = 0;
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$Base_grp$Side" + WhichSide + "$SelectBaseStyle*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Select_HeaderStyle*FUNCTION*Omo*vis_con SET 2\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$SubHeader$Side" + WhichSide + "$Select_SubHead*FUNCTION*Omo*vis_con SET 3\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Select_Graphics*FUNCTION*Omo*vis_con SET 1\0");
			
			//HOME
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style3$Left$txt_Header1*GEOM*TEXT SET " + 
					match.getHomeTeam().getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style3$Left$txt_Header2*GEOM*TEXT SET " + 
					match.getHomeTeam().getTeamName3() + "\0");
			
			if(match.getHomeTeam().getTeamCoach() != null) {
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style3$Left$txt_SubHead1*GEOM*TEXT SET COACH:\0");
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style3$Left$txt_SubHead2*GEOM*TEXT SET " + match.getHomeTeam().getTeamCoach() + "\0");
			}else {
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style3$Left$txt_SubHead1*GEOM*TEXT SET \0");
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style3$Left$txt_SubHead2*GEOM*TEXT SET \0");
			}
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style3$Left$img_Badge*TEXTURE*IMAGE SET "+ logo_path + 
					match.getHomeTeam().getTeamBadge() + "\0");
			
			//AWAY
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style3$Right$txt_Header1*GEOM*TEXT SET " + 
					match.getAwayTeam().getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style3$Right$txt_Header2*GEOM*TEXT SET " + 
					match.getAwayTeam().getTeamName3() + "\0");
			
			if(match.getAwayTeam().getTeamCoach() != null) {
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style3$Right$txt_SubHead1*GEOM*TEXT SET COACH:\0");
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style3$Right$txt_SubHead2*GEOM*TEXT SET " + match.getAwayTeam().getTeamCoach() + "\0");
			}else {
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style3$Right$txt_SubHead1*GEOM*TEXT SET \0");
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style3$Right$txt_SubHead2*GEOM*TEXT SET \0");
			}
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style3$Right$img_Badge*TEXTURE*IMAGE SET "+ logo_path + 
					match.getAwayTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$SubHeader$Side" + WhichSide + "$Style3$1$txt_SubHead*GEOM*TEXT SET " + "SUBSTITUTES" + "\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$SubHeader$Side" + WhichSide + "$Style3$2$txt_SubHead*GEOM*TEXT SET " + "SUBSTITUTES" + "\0");
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team1$AllPlayers*FUNCTION*Grid*num_row SET " 
					+ match.getHomeSubstitutes().size() + "\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team2$AllPlayers*FUNCTION*Grid*num_row SET " 
					+ match.getAwaySubstitutes().size() + "\0");
			
			for(Player player : match.getHomeSubstitutes()) {	 
				row_id = row_id + 1;
			
				if(player.getSurname() != null) {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team1$AllPlayers$Row" + row_id + 
							"$txt_FirstName*GEOM*TEXT SET " + player.getFirstname() + "\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team1$AllPlayers$Row" + row_id + 
							"$txt_LastName*GEOM*TEXT SET " + player.getSurname() + "\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team1$AllPlayers$Row" + row_id + 
							"$txt_FirstName*ACTIVE SET 1\0");
				}else {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team1$AllPlayers$Row" + row_id + 
							"$txt_FirstName*ACTIVE SET 0\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team1$AllPlayers$Row" + row_id + 
							"$txt_LastName*GEOM*TEXT SET " + player.getFirstname() + "\0");
				}
				
				if(player.getCaptain().equalsIgnoreCase(KabaddiUtil.CAPTAIN)) {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team1$AllPlayers$Row" + row_id + 
							"$SelectCaptainType*FUNCTION*Omo*vis_con SET 1\0");
				}else {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team1$AllPlayers$Row" + row_id + 
							"$SelectCaptainType*FUNCTION*Omo*vis_con SET 0\0");
				}
				
				if(player.getRole() != null) {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team1$AllPlayers$Row" + row_id + 
							"$Role$txt_Number*GEOM*TEXT SET " + player.getRole().toUpperCase() + "\0");
				}else {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team1$AllPlayers$Row" + row_id + 
							"$Role$txt_Number*GEOM*TEXT SET \0");
				}
			}
			
			for(Player subsplayer : match.getAwaySubstitutes()) {
				sub_id = sub_id + 1;
				if(subsplayer.getSurname() != null) {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team2$AllPlayers$Row" + sub_id + 
							"$txt_FirstName*GEOM*TEXT SET " + subsplayer.getFirstname() + "\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team2$AllPlayers$Row" + sub_id + 
							"$txt_LastName*GEOM*TEXT SET " + subsplayer.getSurname() + "\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team2$AllPlayers$Row" + sub_id + 
							"$txt_FirstName*ACTIVE SET 1\0");
				}else {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team2$AllPlayers$Row" + sub_id + 
							"$txt_FirstName*ACTIVE SET 0\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team2$AllPlayers$Row" + sub_id + 
							"$txt_LastName*GEOM*TEXT SET " + subsplayer.getFirstname() + "\0");
				}
				
				if(subsplayer.getCaptain().equalsIgnoreCase(KabaddiUtil.CAPTAIN)) {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team2$AllPlayers$Row" + sub_id + 
							"$SelectCaptainType*FUNCTION*Omo*vis_con SET 1\0");
				}else {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team2$AllPlayers$Row" + sub_id + 
							"$SelectCaptainType*FUNCTION*Omo*vis_con SET 0\0");
				}
				
				if(subsplayer.getRole() != null) {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team2$AllPlayers$Row" + sub_id + 
							"$Role$txt_Number*GEOM*TEXT SET " + subsplayer.getRole().toUpperCase() + "\0");
				}else {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team2$AllPlayers$Row" + sub_id + 
							"$Role$txt_Number*GEOM*TEXT SET \0");
				}
			}
		}
	}
	
	public void populateFFSquad(PrintWriter print_writer,String viz_scene, int teamId, String WhichImageType, Match match, Configurations config, int WhichSide, 
			KabaddiService kabaddiservice) {
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			int row_id= 0;
			int sub_id = 0;
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$Base_grp$Side" + WhichSide + "$SelectBaseStyle*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Select_HeaderStyle*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$SubHeader$Side" + WhichSide + "$Select_SubHead*FUNCTION*Omo*vis_con SET 3\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$Select_Graphics*FUNCTION*Omo*vis_con SET 1\0");
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style1$txt_Header1*GEOM*TEXT SET " + LineUp_Team.getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style1$txt_Header2*GEOM*TEXT SET " + LineUp_Team.getTeamName3() + "\0");
			
			if(LineUp_Team.getTeamCoach() != null) {
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style1$txt_SubHead1*GEOM*TEXT SET COACH:\0");
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style1$txt_SubHead2*GEOM*TEXT SET " + LineUp_Team.getTeamCoach() + "\0");
			}else {
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style1$txt_SubHead1*GEOM*TEXT SET \0");
				print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style1$txt_SubHead2*GEOM*TEXT SET \0");
			}
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$HeaderAllGrp$Side" + WhichSide + "$Style1$img_Badge*TEXTURE*IMAGE SET "+ logo_path + 
					LineUp_Team.getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$SubHeader$Side" + WhichSide + "$Style3$1$txt_SubHead*GEOM*TEXT SET " + "STARTING 7" + "\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$SubHeader$Side" + WhichSide + "$Style3$2$txt_SubHead*GEOM*TEXT SET " + "SUBSTITUTES" + "\0");
			
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team1$AllPlayers*FUNCTION*Grid*num_row SET " 
					+ Playing_Seven.size() + "\0");
			print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team2$AllPlayers*FUNCTION*Grid*num_row SET " 
					+ otherSquad.size() + "\0");
			
			for(Player player : Playing_Seven) {	 
				row_id = row_id + 1;
			
				if(player.getSurname() != null) {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team1$AllPlayers$Row" + row_id + 
							"$txt_FirstName*GEOM*TEXT SET " + player.getFirstname() + "\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team1$AllPlayers$Row" + row_id + 
							"$txt_LastName*GEOM*TEXT SET " + player.getSurname() + "\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team1$AllPlayers$Row" + row_id + 
							"$txt_FirstName*ACTIVE SET 1\0");
				}else {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team1$AllPlayers$Row" + row_id + 
							"$txt_FirstName*ACTIVE SET 0\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team1$AllPlayers$Row" + row_id + 
							"$txt_LastName*GEOM*TEXT SET " + player.getFirstname() + "\0");
				}
				
				if(player.getCaptain().equalsIgnoreCase(KabaddiUtil.CAPTAIN)) {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team1$AllPlayers$Row" + row_id + 
							"$SelectCaptainType*FUNCTION*Omo*vis_con SET 1\0");
				}else {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team1$AllPlayers$Row" + row_id + 
							"$SelectCaptainType*FUNCTION*Omo*vis_con SET 0\0");
				}
				
				if(player.getRole() != null) {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team1$AllPlayers$Row" + row_id + 
							"$Role$txt_Number*GEOM*TEXT SET " + player.getRole().toUpperCase() + "\0");
				}else {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team1$AllPlayers$Row" + row_id + 
							"$Role$txt_Number*GEOM*TEXT SET \0");
				}
			}
			
			for(Player subsplayer : otherSquad) {
				sub_id = sub_id + 1;
				if(subsplayer.getSurname() != null) {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team2$AllPlayers$Row" + sub_id + 
							"$txt_FirstName*GEOM*TEXT SET " + subsplayer.getFirstname() + "\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team2$AllPlayers$Row" + sub_id + 
							"$txt_LastName*GEOM*TEXT SET " + subsplayer.getSurname() + "\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team2$AllPlayers$Row" + sub_id + 
							"$txt_FirstName*ACTIVE SET 1\0");
				}else {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team2$AllPlayers$Row" + sub_id + 
							"$txt_FirstName*ACTIVE SET 0\0");
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team2$AllPlayers$Row" + sub_id + 
							"$txt_LastName*GEOM*TEXT SET " + subsplayer.getFirstname() + "\0");
				}
				
				if(subsplayer.getCaptain().equalsIgnoreCase(KabaddiUtil.CAPTAIN)) {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team2$AllPlayers$Row" + sub_id + 
							"$SelectCaptainType*FUNCTION*Omo*vis_con SET 1\0");
				}else {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team2$AllPlayers$Row" + sub_id + 
							"$SelectCaptainType*FUNCTION*Omo*vis_con SET 0\0");
				}
				
				if(subsplayer.getRole() != null) {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team2$AllPlayers$Row" + sub_id + 
							"$Role$txt_Number*GEOM*TEXT SET " + subsplayer.getRole().toUpperCase() + "\0");
				}else {
					print_writer.println("-1 RENDERER*BACK_LAYER*TREE*$gfx_Fullframes$All$Side" + WhichSide + "$BothTeams$Team2$AllPlayers$Row" + sub_id + 
							"$Role$txt_Number*GEOM*TEXT SET \0");
				}
			}
		}
	}
	private void populateLT(String ValueToProcess, PrintWriter print_writer, Configurations config,int whichSide) throws InterruptedException {
        Map<String, Object> rowData =  KabaddiFunctions.ReadExcel(KabaddiUtil.LT_EXCEL).get(ValueToProcess);
        
		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$Cards$Select_Cards*FUNCTION*Omo*vis_con SET " + "0" + "\0");

        print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide + 
				"$Select_Subline$1$Stat*ACTIVE SET 0\0");
        print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide + 
				"$Select_Subline$2$Title*ACTIVE SET 0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide + 
				"$Select_Subline$3$Title*ACTIVE SET 0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide + 
				"$Select_Subline$4$Title*ACTIVE SET 0\0");
		
        if ((rowData.get("IS PHOTO?") != null ? rowData.get("IS PHOTO?").toString().trim() : "").toString().equalsIgnoreCase("Y")) {
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 1\0");
			
			if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
						excel_photo_path + "\\\\" + (rowData.get("PHOTO") != null ? rowData.get("PHOTO").toString().trim() : "") + KabaddiUtil.PNG_EXTENSION + " \0");
			} else {
				if (!new File("\\\\" + config.getIpAddress() + "\\c\\Images\\GIPKL\\KPI\\"
						+ (rowData.get("PHOTO") != null ? rowData.get("PHOTO").toString().trim() : "") + KabaddiUtil.PNG_EXTENSION).exists()) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 0\0");
				}
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
						config.getIpAddress() + "\\\\" + local_excel_photo_path
						+ (rowData.get("PHOTO") != null ? rowData.get("PHOTO").toString().trim() : "") + KabaddiUtil.PNG_EXTENSION + " \0");
			}
			
        } else {
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 0\0");
        }
        
		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Badge$Side" + whichSide + "$img_Badge*TEXTURE*IMAGE SET " + 
				logo_path + (rowData.get("LOGO") != null ? rowData.get("LOGO").toString().trim() : "") + "\0");
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_FirstName*GEOM*TEXT SET " + 
				(rowData.get("FIRSTNAME") != null ? rowData.get("FIRSTNAME").toString().trim() : "") + "\0");
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET " + 
				(rowData.get("SURNAME") != null ? rowData.get("SURNAME").toString().trim() : "") + "\0");
		
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
				(rowData.get("SUBHEADER1") != null ? rowData.get("SUBHEADER1").toString().trim() : "") + "\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " + 
				(rowData.get("SUBHEADER2") != null ? rowData.get("SUBHEADER2").toString().trim() : "") + "\0");
		
        int cols = rowData.get("COLS") != null ? (rowData.get("COLS") instanceof Number ? ((Number) rowData.get("COLS")).intValue() : Integer.parseInt(rowData.get("COLS").toString().trim())) : 0;
        int rows = rowData.get("ROWS") != null ? (rowData.get("ROWS") instanceof Number ? ((Number) rowData.get("ROWS")).intValue() : Integer.parseInt(rowData.get("ROWS").toString().trim())) : 0;

        // Header of table and All Row
        
        if(rows == 1) {
        	print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide + 
					"$Select_Subline$1$Title*ACTIVE SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide + 
					"$Select_Subline$2$Title*ACTIVE SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide + 
					"$Select_Subline$3$Title*ACTIVE SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide + 
					"$Select_Subline$4$Title*ACTIVE SET 0\0");
			
			for (int j = 1; j <= cols; j++) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide + 
						"$Select_Subline$1$Stats$" + j + "$Dehighlight$txt_Title*GEOM*TEXT SET " + 
						(rowData.get("H" + j) != null ? rowData.get("H" + j).toString().trim() : "") + " \0");
            	
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide + 
						"$Select_Subline$1$Stats$" + j + "$Dehighlight$txt_Value*GEOM*TEXT SET " + 
						(rowData.get("R1" + "." + j) != null ? rowData.get("R1" + "." + j).toString().trim() : "") + " \0");
            }
        }else {
        	for (int j = 1; j <= cols; j++) {
            	print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide + 
    					"$Select_Subline$1$Title$Dehighlight$txt_" + j + "*GEOM*TEXT SET " + 
    					(rowData.get("H" + j) != null ? rowData.get("H" + j).toString().trim() : "") + " \0");
            	
            	print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide + 
    					"$Select_Subline$2$Stat$Dehighlight$fig_" + j + "*GEOM*TEXT SET " + 
    					(rowData.get("R1" + "." + j) != null ? rowData.get("R1" + "." + j).toString().trim() : "") + " \0");
            	print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide + 
    					"$Select_Subline$3$Stat$Dehighlight$fig_" + j + "*GEOM*TEXT SET " + 
    					(rowData.get("R2" + "." + j) != null ? rowData.get("R2" + "." + j).toString().trim() : "") + " \0");
            	print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide + 
    					"$Select_Subline$4$Stat$Dehighlight$fig_" + j + "*GEOM*TEXT SET " + 
    					(rowData.get("R3" + "." + j) != null ? rowData.get("R3" + "." + j).toString().trim() : "") + " \0");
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
				System.out.println(Integer.toString(playerApiId));
				Team team = kabaddiService.getTeams().stream().filter(tm -> tm.getTeamId() == Player.getTeamId()).findAny().orElse(null);
				
				List<PlayByRaids> Raids = new ArrayList<PlayByRaids>();
				//Raids = KabaddiFunctions.LastFiveRaids(playerApiId, match.getApi_Match().getPlay_by_play().getPlayByRaids());
				Raids = KabaddiFunctions.LastFiveRaids(playerApiId, match.getApi_Match().getPlayByRaids());
				for(PlayByRaids rad: Raids) {
					System.out.println("RAID NO. " + rad.getRaid_number() + " OUTCOME : " + rad.getRaid_outcome_id() + " POINTS - " + 
							rad.getTeam().get(0).getPoints().getRaid_points().get(0).getTotalRaidPoints());	
				}
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Last_5_raids$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 1\0");

				switch (Photo.toUpperCase()) {
				case "WITH_PHOTO":
					if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Last_5_raids$TopLine$ImageGrp$Side" + whichSide + "$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
								photo_path + team.getTeamName4() + "\\\\" + Player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
					} else {
						if (!new File("\\\\" + config.getIpAddress() + "\\c\\Images\\GIPKL\\Photos\\"
								+ team.getTeamBadge().toUpperCase() + "\\\\" + Player.getPhoto() + KabaddiUtil.PNG_EXTENSION).exists()) {
						}
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Last_5_raids$TopLine$ImageGrp$Side" + whichSide + "$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
								"\\\\" + config.getIpAddress() + "\\\\" + local_photo_path
								+ team.getTeamBadge().toUpperCase() + "\\\\"
								+ Player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
					}
					break;

				case "WITHOUT_PHOTO":
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Last_5_raids$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 0\0");
					break;
				}
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Last_5_raids$TopLine$Badge$Side" + whichSide + "$img_Badge*TEXTURE*IMAGE SET " + 
						logo_path + team.getTeamBadge() + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Last_5_raids$TopLine$Header$Side" + whichSide + "$txt_FirstName*GEOM*TEXT SET " + 
						Player.getFirstname() + "\0");
				
				if(Player.getSurname() != null && !Player.getSurname().isEmpty()) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Last_5_raids$TopLine$Header$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET " + 
							Player.getSurname() + "\0");
				}else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Last_5_raids$TopLine$Header$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET " + 
							"" + "\0");
				}
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Last_5_raids$TopLine$Header$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
						"" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Last_5_raids$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " + 
						"LAST FIVE RAIDS" + "\0");
				int points =0;
				
				if(Raids!=null) {
					if(Raids.size()<5) {
						for(int i=1;i<= Raids.size();i++) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Last_5_raids$SubLine$Data$Side" + whichSide +"$Points$"+i+"*ACTIVE SET 1\0");
							System.out.println(i+" => total raid point "+Raids.get(i-1).getTeam().get(0).getPoints().getRaid_points().get(0).getTotalRaidPoints());
							// success
							if(Raids.get(i-1).getRaid_outcome_id()==1) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Last_5_raids$SubLine" + 
										"$Data$Side" + whichSide +"$Points$"+i+"$Select_ScoreType*FUNCTION*Omo*vis_con SET 2\0");
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Last_5_raids$SubLine"  + 
										"$Data$Side" + whichSide +"$Points$"+i+"$fig_2*GEOM*TEXT SET "+Raids.get(i-1).getTeam().get(0).getPoints().getRaid_points().get(0).getTotalRaidPoints()+" \0");
							}// Empty Raid
							else if(Raids.get(i-1).getRaid_outcome_id()==2) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Last_5_raids$SubLine"  + 
										"$Data$Side" + whichSide +"$Points$"+i+"$Select_ScoreType*FUNCTION*Omo*vis_con SET 1\0");
							}// UnSuccess
							else if(Raids.get(i-1).getRaid_outcome_id()==3) {
								if(Raids.get(i-1).getTeam().get(0).getPoints().getRaid_points().get(0).getTotalRaidPoints()>0) {
									print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Last_5_raids$SubLine"  + 
											"$Data$Side" + whichSide +"$Points$"+i+"$fig_1*GEOM*TEXT SET "+Raids.get(i-1).getTeam().get(0).getPoints().getRaid_points().get(0).getTotalRaidPoints()+" \0");
								}else {
									print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Last_5_raids$SubLine"  + 
											"$Data$Side" + whichSide +"$Points$"+i+"$fig_1*GEOM*TEXT SET  X \0");
								}
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Last_5_raids$SubLine"  + 
										"$Data$Side" + whichSide +"$Points$"+i+"$Select_ScoreType*FUNCTION*Omo*vis_con SET 0\0");
							}
							points += Raids.get(i-1).getTeam().get(0).getPoints().getRaid_points().get(0).getTotalRaidPoints();
						}
						
						for(int i=Raids.size()+1;i<=5;i++) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Last_5_raids$SubLine"  + 
									"$Data$Side" + whichSide +"$Points$"+i+"*ACTIVE SET 0\0");
						}
					}else {
						for(int i=1;i<=5;i++) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Last_5_raids$SubLine"  + 
									"$Data$Side" + whichSide +"$Points$"+i+"*ACTIVE SET 1\0");
							// success
							if(Raids.get(i-1).getRaid_outcome_id()==1) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Last_5_raids$SubLine" + "$Data$Side" + whichSide + "$Points$" + i + 
										"$Select_ScoreType*FUNCTION*Omo*vis_con SET 2\0");
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Last_5_raids$SubLine" + "$Data$Side" + whichSide + "$Points$" + i + 
										"$fig_2*GEOM*TEXT SET " + Raids.get(i-1).getTeam().get(0).getPoints().getRaid_points().get(0).getTotalRaidPoints() + "\0");
								
							}// Empty Raid
							else if(Raids.get(i-1).getRaid_outcome_id()==2) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Last_5_raids$SubLine" + 
										"$Data$Side"+whichSide +"$Points$"+i+"$Select_ScoreType*FUNCTION*Omo*vis_con SET 1\0");
							}// UnSuccess
							else if(Raids.get(i-1).getRaid_outcome_id()==3) {
								if(Raids.get(i-1).getTeam().get(0).getPoints().getRaid_points().get(0).getTotalRaidPoints()>0) {
									print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Last_5_raids$SubLine"  + "$Data$Side" + whichSide + "$Points$" + i + 
											"$fig_1*GEOM*TEXT SET "+Raids.get(i-1).getTeam().get(0).getPoints().getRaid_points().get(0).getTotalRaidPoints()+" \0");
								}else {
									print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Last_5_raids$SubLine"  + 
											"$Data$Side" + whichSide +"$Points$"+i+"$fig_1*GEOM*TEXT SET X \0");
								}
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Last_5_raids$SubLine" + 
										"$Data$Side"+whichSide +"$Points$"+i+"$Select_ScoreType*FUNCTION*Omo*vis_con SET 0\0");
							}
							points += Raids.get(i-1).getTeam().get(0).getPoints().getRaid_points().get(0).getTotalRaidPoints();
						}
					}
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Last_5_raids$SubLine"+ 
							"$Data$Side" +whichSide +"$Total_Ponts$txt_Value*GEOM*TEXT SET "+points+" \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Last_5_raids$SubLine"+ 
							"$Data$Side" + whichSide +"$Total_Ponts$txt_Stat*GEOM*TEXT SET "+"PTS"+" \0");
					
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
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$Cards$Select_Cards*FUNCTION*Omo*vis_con SET " + "0" + "\0");

			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 0\0");

			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Badge$Side" + whichSide + "$img_Badge*TEXTURE*IMAGE SET " + 
					logo_path + team.get(st.getClubId() - 1).getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_FirstName*GEOM*TEXT SET " + 
					st.getName() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*ACTIVE SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET " + 
					"" + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
					"" + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
					"" + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " + 
					st.getRole().toUpperCase() + " - " + team.get(st.getClubId() - 1).getTeamName1().toUpperCase() + "\0");
			
			switch(cardType.toUpperCase())
			{
			case "NONE":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$Cards$Select_Cards*FUNCTION*Omo*vis_con SET 0 \0");
				
				break;
			case "YELLOW":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$Cards$Select_Cards*FUNCTION*Omo*vis_con SET 2 \0");
				
				break;
			case "RED":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$Cards$Select_Cards*FUNCTION*Omo*vis_con SET 3 \0");
				
				break;
			case "GREEN":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$Cards$Select_Cards*FUNCTION*Omo*vis_con SET 1 \0");
				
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
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Substitute$TopLine$ImageGrp$Side1$Select_Image*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Substitute$TopLine$Header$Side1$Select_Arrow*FUNCTION*Omo*vis_con SET 0 \0");

			if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Substitute$TopLine$ImageGrp$Side1$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
						photo_path + team.getTeamBadge() + "\\\\" + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
			} else {
				if (!new File("\\\\" + config.getIpAddress() + "\\c\\Images\\GIPKL\\Photos\\"
						+ team.getTeamBadge().toUpperCase() + "\\\\" + player.getPhoto() + KabaddiUtil.PNG_EXTENSION).exists()) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Substitute$TopLine$ImageGrp$Side1$Select_Image*FUNCTION*Omo*vis_con SET 0\0");

				}
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Substitute$TopLine$ImageGrp$Side1$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
						config.getIpAddress() + "\\\\" + local_photo_path+ team.getTeamBadge().toUpperCase() + "\\\\"
						+ player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
			}

			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Substitute$TopLine$Badge$Side1$img_Badge*TEXTURE*IMAGE SET " + 
					logo_path + team.getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Substitute$TopLine$Header$Side1$txt_FirstName*GEOM*TEXT SET " + 
					player.getFirstname() + "\0");
			
			if(player.getSurname() != null && !player.getSurname().isEmpty()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Substitute$TopLine$Header$Side1$txt_LastName*ACTIVE SET 1\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Substitute$TopLine$Header$Side1$txt_LastName*GEOM*TEXT SET " + 
						player.getSurname() + "\0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Substitute$TopLine$Header$Side1$txt_LastName*ACTIVE SET 0\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Substitute$TopLine$Header$Side1$txt_LastName*GEOM*TEXT SET " + 
						"" + "\0");
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Substitute$TopLine$Info$Side1$txt_PlayerName*GEOM*TEXT SET " + 
					"" + "\0");
			
			
			//----------------------------------------------------- out player -------------------------------------------------//
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Substitute$TopLine$ImageGrp$Side2$Select_Image*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Substitute$TopLine$Header$Side2$Select_Arrow*FUNCTION*Omo*vis_con SET 0 \0");

			if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Substitute$TopLine$ImageGrp$Side2$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
						photo_path + team.getTeamBadge() + "\\\\" + plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
			} else {
				if (!new File("\\\\" + config.getIpAddress() + "\\c\\Images\\GIPKL\\Photos\\"
						+ team.getTeamBadge().toUpperCase() + "\\\\" + plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION).exists()) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Substitute$TopLine$ImageGrp$Side2$Select_Image*FUNCTION*Omo*vis_con SET 0\0");

				}
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Substitute$TopLine$ImageGrp$Side2$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
						config.getIpAddress() + "\\\\" + local_photo_path + team.getTeamBadge().toUpperCase() + "\\\\"
						+ plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
			}

			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Substitute$TopLine$Badge$Side2$img_Badge*TEXTURE*IMAGE SET " + 
					logo_path + team.getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Substitute$TopLine$Header$Side2$txt_FirstName*GEOM*TEXT SET " + 
					plyr.getFirstname() + "\0");
			
			if(plyr.getSurname() != null && !plyr.getSurname().isEmpty()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Substitute$TopLine$Header$Side2$txt_LastName*ACTIVE SET 1\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Substitute$TopLine$Header$Side2$txt_LastName*GEOM*TEXT SET " + 
						player.getSurname() + "\0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Substitute$TopLine$Header$Side2$txt_LastName*ACTIVE SET 0\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Substitute$TopLine$Header$Side2$txt_LastName*GEOM*TEXT SET " + 
						"" + "\0");
			}
			
			if(plyr.getRole() != null) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Substitute$TopLine$Info$Side2$txt_PlayerName*GEOM*TEXT SET " + 
						plyr.getRole().toUpperCase() + "\0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Substitute$TopLine$Info$Side2$txt_PlayerName*GEOM*TEXT SET " + 
						"" + "\0");
			}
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
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$Cards$Select_Cards*FUNCTION*Omo*vis_con SET " + "0" + "\0");

			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 1\0");

			switch (Photo.toUpperCase()) {
			case "WITH_PHOTO":
				if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
							photo_path + team.getTeamBadge() + "\\\\" + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				} else {
					if (!new File("\\\\" + config.getIpAddress() + "\\c\\Images\\GIPKL\\Photos\\"
							+ team.getTeamBadge().toUpperCase() + "\\\\" + player.getPhoto() + KabaddiUtil.PNG_EXTENSION).exists()) {
					}
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
							"\\\\" + config.getIpAddress() + "\\\\" + local_photo_path + team.getTeamBadge().toUpperCase() + "\\\\"
							+ player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				}
				break;

			case "WITHOUT_PHOTO":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 0\0");
				break;
			}

			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Badge$Side" + whichSide + "$img_Badge*TEXTURE*IMAGE SET " + 
					logo_path + team.getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_FirstName*GEOM*TEXT SET " + 
					player.getFirstname() + "\0");
			
			if(player.getSurname() != null && !player.getSurname().isEmpty()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*ACTIVE SET 1\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET " + 
						player.getSurname() + "\0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*ACTIVE SET 0\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET " + 
						"" + "\0");
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
					"" + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
					"" + "\0");
			
			if(player.getRole() != null) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " + 
						player.getRole().toUpperCase() + "\0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " + 
						"" + "\0");
			}
			
			switch(cardType.toUpperCase())
			{
			case "YELLOW":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$Cards$Select_Cards*FUNCTION*Omo*vis_con SET 2 \0");
				TimeUnit.MILLISECONDS.sleep(l);
				break;
			case "RED":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$Cards$Select_Cards*FUNCTION*Omo*vis_con SET 3 \0");
				TimeUnit.MILLISECONDS.sleep(l);
				break;
			case "GREEN":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$Cards$Select_Cards*FUNCTION*Omo*vis_con SET 1 \0");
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
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$Cards$Select_Cards*FUNCTION*Omo*vis_con SET " + "0" + "\0");

			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 0\0");
			
			if(ns.getSponsor() != null && !ns.getSponsor().isEmpty()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Badge$Side" + whichSide + "$img_Badge*TEXTURE*IMAGE SET " + 
						logo_path + ns.getSponsor() + "\0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Badge$Side" + whichSide + "$img_Badge*TEXTURE*IMAGE SET " + 
						logo_path + "EVENT" + "\0");
			}
			
			if(ns.getFirstname() == null) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_FirstName*GEOM*TEXT SET " + 
						ns.getSurname().toUpperCase() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET \0");
				TimeUnit.MILLISECONDS.sleep(l);
			}else if(ns.getSurname() == null) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_FirstName*GEOM*TEXT SET " + 
						ns.getFirstname().toUpperCase() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET \0");
				TimeUnit.MILLISECONDS.sleep(l);
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_FirstName*GEOM*TEXT SET " + 
						ns.getFirstname().toUpperCase() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET " + 
						ns.getSurname().toUpperCase() + "\0");
				TimeUnit.MILLISECONDS.sleep(l);
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
					"" + "\0");
			if(ns.getSubLine() != null) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " + 
						ns.getSubLine().toUpperCase() + "\0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " + 
						"" + "\0");
			}
			
			TimeUnit.MILLISECONDS.sleep(l);
			
		}
	}
	
	public void populateNameSuperPlayer(PrintWriter print_writer, String viz_scene,int playerId,
			String captainWicketKeeper,String Photo, List<Player> plyr, Match match, String broadcaster, KabaddiService kabaddiservice, Configurations config,
			int whichSide) throws InterruptedException {
		if (match == null) {
			this.status = "ERROR: Match is null";
		} else {
			String Home_or_Away = "";
			Player player = kabaddiservice.getAllPlayer().stream().filter(plyrs -> plyrs.getPlayerId() == playerId).findAny().orElse(null);
			Team team = kabaddiservice.getTeams().stream().filter(tms -> tms.getTeamId() == player.getTeamId()).findAny().orElse(null);
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$Cards$Select_Cards*FUNCTION*Omo*vis_con SET " + "0" + "\0");

			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 1\0");

			switch (Photo.toUpperCase()) {
			case "WITH_PHOTO":
				if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
							photo_path + team.getTeamBadge() + "\\\\" + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				} else {
					if (new File("\\\\" + config.getIpAddress() + "\\c\\Images\\GIPKL\\Photos\\"
							+ team.getTeamBadge().toUpperCase() + "\\" + player.getPhoto() + KabaddiUtil.PNG_EXTENSION).exists()) {
					}else {
					}
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
							"\\\\" + config.getIpAddress() + local_photo_path
							+ team.getTeamBadge().toUpperCase() + "\\\\"
							+ player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				}
				break;

			case "WITHOUT_PHOTO":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 0\0");
				break;
			}

			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Badge$Side" + whichSide + "$img_Badge*TEXTURE*IMAGE SET " + 
					logo_path + team.getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_FirstName*GEOM*TEXT SET " + 
					player.getFirstname() + "\0");
			
			Home_or_Away = team.getTeamName1();
			if(player.getSurname() != null && !player.getSurname().isEmpty()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*ACTIVE SET 1\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET " + 
						player.getSurname() + "\0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*ACTIVE SET 0\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET " + 
						"" + "\0");
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
					"" + "\0");
			
//			if(player.getRole() != null) {
//				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
//						player.getRole().toUpperCase() + "\0");
//			}else {
//				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
//						"" + "\0");
//			}
			
			
			TimeUnit.MILLISECONDS.sleep(4);
			switch (captainWicketKeeper.toUpperCase()) {
			case "CAPTAIN":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " + 
						captainWicketKeeper.toUpperCase() + " - " + Home_or_Away + "\0");
				break;
			case "PLAYER OF THE MATCH":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " + 
						captainWicketKeeper.toUpperCase() + "\0");
				break;
			case "GAME CHANGER":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " + 
						"GAME CHANGER OF THE MATCH" + "\0");
				break;
			case "PLAYER":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " + 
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
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$1$Stats$2$Dehighlight$Geom_MaxSize*FUNCTION*Maxsize*DEFAULT_SCALE_X SET 1.2 \0");
			
			Player player = kabaddiservice.getAllPlayer().stream().filter(plyrs -> plyrs.getPlayerId() == playerId).findAny().orElse(null);
			Team team = kabaddiservice.getTeams().stream().filter(tms -> tms.getTeamId() == player.getTeamId()).findAny().orElse(null);
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$Cards$Select_Cards*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 1\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$1$Stats$1$Dehighlight$Geom_MaxSize*FUNCTION*Maxsize*WIDTH_X SET 80.0 \0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$1$Stats$2*TRANSFORMATION*POSITION*X SET 95.0 \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$1$Stats$3*TRANSFORMATION*POSITION*X SET 243.0 \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$1$Stats$3$Dehighlight$Geom_MaxSize*FUNCTION*Maxsize*WIDTH_X SET 80.0 \0");
			switch (Photo.toUpperCase()) {
			case "WITH_PHOTO":
				if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image$img_Player*TEXTURE*IMAGE SET " +
							photo_path + team.getTeamBadge() + "\\\\" + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				} else {
					if (!new File("\\\\" + config.getIpAddress() + "\\c\\Images\\GIPKL\\Photos\\"
							+ team.getTeamBadge().toUpperCase() + "\\\\" + player.getPhoto() + KabaddiUtil.PNG_EXTENSION).exists()) {
					}
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image$img_Player*TEXTURE*IMAGE SET " +
							"\\\\" + config.getIpAddress() + "\\\\" + local_photo_path
							+ team.getTeamBadge().toUpperCase() + "\\\\"
							+ player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				}
				break;
			case "WITHOUT_PHOTO":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 0\0");
				break;
			}
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Badge$Side" + whichSide + "$img_Badge*TEXTURE*IMAGE SET " +
					logo_path + team.getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_FirstName*GEOM*TEXT SET " +
					player.getFirstname() + "\0");
			
			if(player.getSurname() != null && !player.getSurname().isEmpty()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*ACTIVE SET 1\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET " +
						player.getSurname() + "\0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*ACTIVE SET 0\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET " +
						"" + "\0");
			}
			
			if(playerOfMatchOrNot.equalsIgnoreCase("DEFENDER_OF_THE_MATCH")) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " +
						"DEFENDER OF THE MATCH" + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " +
						"" + "\0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " +
						"TONIGHT" + "\0");
				
				if(player.getRole() != null) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " +
							player.getRole().toUpperCase() + "\0");
				}else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " +
							"" + "\0");
				}
			}
			
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$1$Title*ACTIVE SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$2$Title*ACTIVE SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$3$Title*ACTIVE SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$4$Title*ACTIVE SET 0\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$1$Stats$1$Dehighlight$txt_Title*GEOM*TEXT SET TACKLES \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$1$Stats$2$Dehighlight$txt_Title*GEOM*TEXT SET TACKLE POINTS\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$1$Stats$3$Dehighlight$txt_Title*GEOM*TEXT SET TACKLE SR\0");
			
			if(Integer.parseInt(team.getTeamApiId()) == Integer.parseInt(match.getApi_Match().getHomeTeam().getTeamApiId())) {
				for(PlayerStats plyrStat : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
					if(Integer.valueOf(plyrStat.getPlayerId()) == Integer.parseInt(player.getPlayerAPIId())) {
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
								"$Select_Subline$1$Stats$1$Dehighlight$txt_Value*GEOM*TEXT SET " +
								plyrStat.getTackles().get(0).getTotalTackles() + " \0");
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
								"$Select_Subline$1$Stats$2$Dehighlight$txt_Value*GEOM*TEXT SET " +
								plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + " \0");
						if(plyrStat.getTackles().get(0).getTotalTackles() > 0) {
							double sr_val = ((plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() /
									(double)plyrStat.getTackles().get(0).getTotalTackles()));
							sr_val = sr_val* 100;
							
							if(sr_val > 0) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
										"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + (int)sr_val + " \0");
							}else {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
										"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + "-" + " \0");
							}
						}else {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
									"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + "-" + " \0");
						}
					}
				}
			}else if(Integer.parseInt(team.getTeamApiId()) == Integer.valueOf(match.getApi_Match().getAwayTeam().getTeamApiId())) {
				for(PlayerStats plyrStat : match.getApi_Match().getAwayTeamStats().getPlayerStats()) {
					if(Integer.valueOf(plyrStat.getPlayerId()) == Integer.parseInt(player.getPlayerAPIId())) {
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
								"$Select_Subline$1$Stats$1$Dehighlight$txt_Value*GEOM*TEXT SET " +
								plyrStat.getTackles().get(0).getTotalTackles() + " \0");
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
								"$Select_Subline$1$Stats$2$Dehighlight$txt_Value*GEOM*TEXT SET " +
								plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + " \0");
						
						if(plyrStat.getTackles().get(0).getTotalTackles() > 0) {
							double sr_val = (((double)plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() /
									(double)plyrStat.getTackles().get(0).getTotalTackles()) * 100);
							
							if(sr_val > 0) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
										"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + (int)sr_val + " \0");
							}else {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
										"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + "-" + " \0");
							}
						}else {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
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
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_SuperPoints$Select_TopInfo*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			if(player.getSurname() != null) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_SuperPoints$TopLine$Header$Side1$txt_FirstName*GEOM*TEXT SET " + 
						player.getFirstname() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_SuperPoints$TopLine$Header$Side1$txt_LastName*GEOM*TEXT SET " + 
						player.getSurname() + "\0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_SuperPoints$TopLine$Header$Side1$txt_FirstName*GEOM*TEXT SET " + 
						player.getFirstname() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_SuperPoints$TopLine$Header$Side1$txt_LastName*GEOM*TEXT SET " + 
						"" + "\0");
			}
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_SuperPoints$TopLine$Header$Side1$txt-Info1*GEOM*TEXT SET " + 
					team.getTeamName1() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_SuperPoints$TopLine$ImageGrp$Side1$Select_Image*FUNCTION*Omo*vis_con SET 1\0");
			
			switch (Photo.toUpperCase()) {
			case "WITH_PHOTO":
				if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_SuperPoints$TopLine$ImageGrp$Side1$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
							photo_path + team.getTeamBadge() + "\\\\" + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				} else {
					if (!new File("\\\\" + config.getIpAddress() + "\\c\\Images\\GIPKL\\Photos\\"
							+ team.getTeamBadge().toUpperCase() + "\\\\" + player.getPhoto() + KabaddiUtil.PNG_EXTENSION).exists()) {
					}
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_SuperPoints$TopLine$ImageGrp$Side1$Select_Image$img_Player*TEXTURE*IMAGE SET " + 
							"\\\\" + config.getIpAddress() + "\\\\" + local_photo_path+ team.getTeamBadge().toUpperCase() + "\\\\"+ player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				}
				break;

			case "WITHOUT_PHOTO":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_SuperPoints$TopLine$ImageGrp$Side1$Select_Image*FUNCTION*Omo*vis_con SET 0\0");
				break;
			}
			
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_SuperPoints$TopLine$Badge$Side1$img_Badge*TEXTURE*IMAGE SET " + logo_path + team.getTeamBadge() + "\0");
			
			switch (superTenOrHighFive.toUpperCase()) {
			case "SUPERTEN":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_SuperPoints$SubLine$Data$Side1$1$txt_Stat*GEOM*TEXT SET " + 
						"RAIDS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_SuperPoints$SubLine$Data$Side1$2$txt_Stat*GEOM*TEXT SET " + 
						"RAID POINTS" + "\0");
				if(Integer.parseInt(team.getTeamApiId()) == Integer.parseInt(match.getHomeTeam().getTeamApiId())) {
					for(PlayerStats plyrstats : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
						if(plyrstats.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_SuperPoints$SubLine$Data$Side1$1$txt_Value*GEOM*TEXT SET " + 
									plyrstats.getRaids().get(0).getTotalRaids() + "\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_SuperPoints$SubLine$Data$Side1$2$txt_Value*GEOM*TEXT SET " + 
									plyrstats.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints()+ "\0");
						}
					}
				}else if(Integer.parseInt(team.getTeamApiId()) == Integer.parseInt(match.getAwayTeam().getTeamApiId())) {
					for(PlayerStats plyrstats : match.getApi_Match().getAwayTeamStats().getPlayerStats()) {
						if(plyrstats.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_SuperPoints$SubLine$Data$Side1$1$txt_Value*GEOM*TEXT SET " + 
									plyrstats.getRaids().get(0).getTotalRaids() + "\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_SuperPoints$SubLine$Data$Side1$2$txt_Value*GEOM*TEXT SET " + 
									plyrstats.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
						}
					}
				}
				for(int i=1; i<=3; i++) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_SuperPoints$AnimationWipe$Loop"+i+"$txt_Stat*GEOM*TEXT SET " + 
							"SUPER" + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_SuperPoints$AnimationWipe$Loop"+i+"$txt_Value*GEOM*TEXT SET " + 
							"10" + "\0");
				}
				break;

			case "HIGHFIVE":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_SuperPoints$SubLine$Data$Side1$1$txt_Stat*GEOM*TEXT SET " + 
						"TACKLES" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_SuperPoints$SubLine$Data$Side1$2$txt_Stat*GEOM*TEXT SET " + 
						"TACKLE POINTS" + "\0");
				
				if(Integer.parseInt(team.getTeamApiId()) == Integer.parseInt(match.getHomeTeam().getTeamApiId())) {
					for(PlayerStats plyrstats : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
						if(plyrstats.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_SuperPoints$SubLine$Data$Side1$1$txt_Value*GEOM*TEXT SET " + 
									plyrstats.getTackles().get(0).getTotalTackles()+ "\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_SuperPoints$SubLine$Data$Side1$2$txt_Value*GEOM*TEXT SET " + 
									plyrstats.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints()+ "\0");
						}
					}
				}else if(Integer.parseInt(team.getTeamApiId()) == Integer.parseInt(match.getAwayTeam().getTeamApiId())) {
					for(PlayerStats plyrstats : match.getApi_Match().getAwayTeamStats().getPlayerStats()) {
						if(plyrstats.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_SuperPoints$SubLine$Data$Side1$1$txt_Value*GEOM*TEXT SET " + 
									plyrstats.getTackles().get(0).getTotalTackles() + "\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_SuperPoints$SubLine$Data$Side1$2$txt_Value*GEOM*TEXT SET " + 
									plyrstats.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints()+ "\0");
						}
					}
				}
				for(int i=1; i<=3; i++) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_SuperPoints$AnimationWipe$Loop"+i+"$txt_Stat*GEOM*TEXT SET " + 
							"HIGH  -" + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_SuperPoints$AnimationWipe$Loop"+i+"$txt_Value*GEOM*TEXT SET " + 
							"5" + "\0");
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
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$Cards$Select_Cards*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 1\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$1$Stats$3*TRANSFORMATION*POSITION*X SET 170.0 \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$1$Stats$4*TRANSFORMATION*POSITION*X SET 254.0 \0");
			
			switch (withOrWithoutPhoto.toUpperCase()) {
			case "WITH_PHOTO":
				if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image$img_Player*TEXTURE*IMAGE SET " +
							photo_path + team.getTeamBadge() + "\\\\" + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				} else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image$img_Player*TEXTURE*IMAGE SET " +
							"\\\\" + config.getIpAddress() + "\\\\" + local_photo_path
							+ team.getTeamBadge().toUpperCase() + "\\\\"
							+ player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				}
				break;
			case "WITHOUT_PHOTO":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 0\0");
				break;
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Badge$Side" + whichSide + "$img_Badge*TEXTURE*IMAGE SET " +
					logo_path + team.getTeamBadge() + "\0");
			
			
			if(player.getSurname() != null && !player.getSurname().isEmpty()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_FirstName*GEOM*TEXT SET " +
						player.getFirstname() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET " +
						player.getSurname() + "\0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_FirstName*GEOM*TEXT SET " +
						player.getFirstname() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET " +
						"" + "\0");
			}
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " +
					"" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " +
					match.getTournament() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$1$Title*ACTIVE SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$2$Title*ACTIVE SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$3$Title*ACTIVE SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$4$Title*ACTIVE SET 0\0");
			
			switch(raiderOrDefender.toUpperCase()) {
			case "RAIDER":
				switch(whatToProcess.toUpperCase()) {
				case "POPULATE-L3-THIS_SERIES_HOME":
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$2*TRANSFORMATION*POSITION*X SET 71.0"
							+ " \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$3*TRANSFORMATION*POSITION*X SET 172.0 \0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$1$Dehighlight$Geom_MaxSize*FUNCTION*Maxsize*WIDTH_X SET 65.0 \0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$3$Dehighlight$Geom_MaxSize*FUNCTION*Maxsize*WIDTH_X SET 65.0 \0");
					
//					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
//							"$Select_Subline$1$Stats$1*TRANSFORMATION*POSITION*X SET -20.0 \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$1$Dehighlight$txt_Title*GEOM*TEXT SET MATCHES \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$2$Dehighlight$txt_Title*GEOM*TEXT SET RAID POINTS \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$3$Dehighlight$txt_Title*GEOM*TEXT SET RAID SR \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$4$Dehighlight$txt_Title*GEOM*TEXT SET SUPER 10s \0");
					if(pmData.getTotalRaids()>0) {
						sr_val = ((double)  pmData.getTotalRaidPoints()/(double) pmData.getTotalRaids())* 100;
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
								"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + (int)sr_val+ " \0");
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
								"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + "-"+ " \0");
					}
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$1$Dehighlight$txt_Value*GEOM*TEXT SET " +
							pmData.getMatches() + " \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$2$Dehighlight$txt_Value*GEOM*TEXT SET " +
							pmData.getTotalRaidPoints() + " \0");
					if(pmData.getSuperTen()>0) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
								"$Select_Subline$1$Stats$4$Dehighlight$txt_Value*GEOM*TEXT SET " + pmData.getSuperTen() + " \0");
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
								"$Select_Subline$1$Stats$4$Dehighlight$txt_Value*GEOM*TEXT SET " + "-" + " \0");
					}
					break;
				case "POPULATE-L3-THIS_SERIES_SUPER_RAIDS_TACKLES":
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$2*TRANSFORMATION*POSITION*X SET 95.0"
							+ " \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$3*TRANSFORMATION*POSITION*X SET 243.0 \0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$1$Dehighlight$Geom_MaxSize*FUNCTION*Maxsize*WIDTH_X SET 70.0 \0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$3$Dehighlight$Geom_MaxSize*FUNCTION*Maxsize*WIDTH_X SET 80.0 \0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$1$Dehighlight$txt_Title*GEOM*TEXT SET RAID POINTS \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$2$Dehighlight$txt_Title*GEOM*TEXT SET RAID SR \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$3$Dehighlight$txt_Title*GEOM*TEXT SET SUPER RAIDS \0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$1$Dehighlight$txt_Value*GEOM*TEXT SET " +
							pmData.getTotalRaidPoints() + " \0");
					if(pmData.getTotalRaids()>0) {
						sr_val = ((double)  pmData.getTotalRaidPoints()/(double) pmData.getTotalRaids())* 100;
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
								"$Select_Subline$1$Stats$2$Dehighlight$txt_Value*GEOM*TEXT SET " + (int)sr_val+ " \0");
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
								"$Select_Subline$1$Stats$2$Dehighlight$txt_Value*GEOM*TEXT SET " + "-"+ " \0");
					}
					if(pmData.getSuperRaids()>0) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
								"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + pmData.getSuperRaids() + " \0");
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
								"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + "-" + " \0");
					}
					break;
				}
				break;
				
			case "DEFENDER":
				switch(whatToProcess.toUpperCase()) {
				case "POPULATE-L3-THIS_SERIES_HOME":
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$2*TRANSFORMATION*POSITION*X SET 71.0"
							+ " \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$3*TRANSFORMATION*POSITION*X SET 172.0 \0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$1$Dehighlight$Geom_MaxSize*FUNCTION*Maxsize*WIDTH_X SET 65.0 \0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$3$Dehighlight$Geom_MaxSize*FUNCTION*Maxsize*WIDTH_X SET 65.0 \0");
					
//					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
//							"$Select_Subline$1$Stats$1*TRANSFORMATION*POSITION*X SET -20.0 \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$1$Dehighlight$txt_Title*GEOM*TEXT SET MATCHES \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$2$Dehighlight$txt_Title*GEOM*TEXT SET TACKLE POINTS \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$3$Dehighlight$txt_Title*GEOM*TEXT SET TACKLE SR \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$4$Dehighlight$txt_Title*GEOM*TEXT SET HIGH-5s \0");
					if(pmData.getTotalTackles()>0) {
						sr_val = ((double)pmData.getTotalTacklePoints()/(double)pmData.getTotalTackles())*100;
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
								"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + (int)sr_val + " \0");
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
								"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + "-" + " \0");
					}
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$1$Dehighlight$txt_Value*GEOM*TEXT SET " +
							pmData.getMatches() + " \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$2$Dehighlight$txt_Value*GEOM*TEXT SET " +
							pmData.getTotalTacklePoints() + " \0");
					if(pmData.getHighFive() > 0) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
								"$Select_Subline$1$Stats$4$Dehighlight$txt_Value*GEOM*TEXT SET " + pmData.getHighFive() + " \0");
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
								"$Select_Subline$1$Stats$4$Dehighlight$txt_Value*GEOM*TEXT SET " +"-" + " \0");
					}
					break;
				case "POPULATE-L3-THIS_SERIES_SUPER_RAIDS_TACKLES":
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$2*TRANSFORMATION*POSITION*X SET 95.0"
							+ " \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$3*TRANSFORMATION*POSITION*X SET 243.0 \0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$1$Dehighlight$Geom_MaxSize*FUNCTION*Maxsize*WIDTH_X SET 70.0 \0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$3$Dehighlight$Geom_MaxSize*FUNCTION*Maxsize*WIDTH_X SET 80.0 \0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$1$Dehighlight$txt_Title*GEOM*TEXT SET TACKLE POINTS \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$2$Dehighlight$txt_Title*GEOM*TEXT SET TACKLE SR \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$3$Dehighlight$txt_Title*GEOM*TEXT SET SUPER TACKLES \0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
							"$Select_Subline$1$Stats$1$Dehighlight$txt_Value*GEOM*TEXT SET " +
							pmData.getTotalTacklePoints() + " \0");
					
					if(pmData.getTotalTackles()>0) {
						sr_val = ((double)pmData.getTotalTacklePoints()/(double)pmData.getTotalTackles())*100;
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
								"$Select_Subline$1$Stats$2$Dehighlight$txt_Value*GEOM*TEXT SET " + (int)sr_val + " \0");
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
								"$Select_Subline$1$Stats$2$Dehighlight$txt_Value*GEOM*TEXT SET " + "-" + " \0");
					}
					if(pmData.getSuperTackle() > 0) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
								"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + pmData.getSuperTackle() + " \0");
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
								"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " +"-" + " \0");
					}
					break;
				}
				break;
			}
		}
	}
	
	public void populatePlayerRaid(PrintWriter print_writer, String viz_scene,int playerId,String playerOfMatchOrNot,String Photo,
			List<Player> plyr, Match match, String broadcaster, KabaddiService kabaddiservice, Configurations config,
			int whichSide) throws InterruptedException {
		if (match == null) {
			this.status = "ERROR: Match is null";
		} else {
			
			Player player = kabaddiservice.getAllPlayer().stream().filter(plyrs -> plyrs.getPlayerId() == playerId).findAny().orElse(null);
			Team team = kabaddiservice.getTeams().stream().filter(tms -> tms.getTeamId() == player.getTeamId()).findAny().orElse(null);
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$Cards$Select_Cards*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 1\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$1$Stats$2*TRANSFORMATION*POSITION*X SET 95.0 \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$1$Stats$3*TRANSFORMATION*POSITION*X SET 243.0 \0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$1$Stats$1$Dehighlight$Geom_MaxSize*FUNCTION*Maxsize*WIDTH_X SET 80.0 \0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$1$Stats$3$Dehighlight$Geom_MaxSize*FUNCTION*Maxsize*WIDTH_X SET 80.0 \0");
			switch (Photo.toUpperCase()) {
			case "WITH_PHOTO":
				if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image$img_Player*TEXTURE*IMAGE SET " +
							photo_path + team.getTeamBadge() + "\\\\" + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				} else {
					if (!new File("\\\\" + config.getIpAddress() + "\\c\\Images\\GIPKL\\Photos\\"
							+ team.getTeamBadge().toUpperCase() + "\\\\" + player.getPhoto() + KabaddiUtil.PNG_EXTENSION).exists()) {
					}
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image$img_Player*TEXTURE*IMAGE SET " +
							"\\\\" + config.getIpAddress() + "\\\\" + local_photo_path
							+ team.getTeamBadge().toUpperCase() + "\\\\"
							+ player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				}
				break;
			case "WITHOUT_PHOTO":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 0\0");
				break;
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Badge$Side" + whichSide + "$img_Badge*TEXTURE*IMAGE SET " +
					logo_path + team.getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_FirstName*GEOM*TEXT SET " +
					player.getFirstname() + "\0");
			
			if(player.getSurname() != null && !player.getSurname().isEmpty()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET " +
						player.getSurname() + "\0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET " +
						"" + "\0");
			}
			
			if(playerOfMatchOrNot.equalsIgnoreCase("RAIDER_OF_THE_MATCH")) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " +
						"RAIDER OF THE MATCH" + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " +
						"" + "\0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " +
						"TONIGHT" + "\0");
				
				if(player.getRole() != null) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*ACTIVE SET 1\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " +
							player.getRole().toUpperCase() + "\0");
				}else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*ACTIVE SET 0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " +
							"" + "\0");
				}
			}
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$1$Title*ACTIVE SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$2$Title*ACTIVE SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$3$Title*ACTIVE SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$4$Title*ACTIVE SET 0\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$1$Stats$1$Dehighlight$txt_Title*GEOM*TEXT SET RAIDS \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$1$Stats$2$Dehighlight$txt_Title*GEOM*TEXT SET RAID POINTS\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$1$Stats$3$Dehighlight$txt_Title*GEOM*TEXT SET RAID SR\0");
			
			if(Integer.parseInt(team.getTeamApiId()) == Integer.parseInt(match.getApi_Match().getHomeTeam().getTeamApiId())) {
				for(PlayerStats plyrStat : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
					if(Integer.valueOf(plyrStat.getPlayerId()) == Integer.parseInt(player.getPlayerAPIId())) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
								"$Select_Subline$1$Stats$1$Dehighlight$txt_Value*GEOM*TEXT SET " +
								plyrStat.getRaids().get(0).getTotalRaids() + " \0");
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
								"$Select_Subline$1$Stats$2$Dehighlight$txt_Value*GEOM*TEXT SET " +
								plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + " \0");
						
						if(plyrStat.getRaids().get(0).getTotalRaids() > 0) {
							double sr_val = (((double)plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() /
									(double)plyrStat.getRaids().get(0).getTotalRaids()) * 100);
							
							if(sr_val > 0) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
										"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + (int)sr_val + " \0");
							}else {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
										"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + "-" + " \0");
							}
						}else {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
									"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + "-" + " \0");
						}
					}
				}
			}else if(Integer.parseInt(team.getTeamApiId()) == Integer.parseInt(match.getApi_Match().getAwayTeam().getTeamApiId())) {
				for(PlayerStats plyrStat : match.getApi_Match().getAwayTeamStats().getPlayerStats()) {
					if(Integer.valueOf(plyrStat.getPlayerId()) == Integer.parseInt(player.getPlayerAPIId())) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
								"$Select_Subline$1$Stats$1$Dehighlight$txt_Value*GEOM*TEXT SET " +
								plyrStat.getRaids().get(0).getTotalRaids() + " \0");
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
								"$Select_Subline$1$Stats$2$Dehighlight$txt_Value*GEOM*TEXT SET " +
								plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + " \0");
						
						if(plyrStat.getRaids().get(0).getTotalRaids() > 0) {
							double sr_val = (((double)plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() /
									(double)plyrStat.getRaids().get(0).getTotalRaids()) * 100);
							
							if(sr_val > 0) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
										"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + (int)sr_val+ " \0");
							}else {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
										"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " + "-" + " \0");
							}
						}else {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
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
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$Cards$Select_Cards*FUNCTION*Omo*vis_con SET " + "0" + "\0");
//			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
//					"$Select_Subline$1$Stats*TRANSFORMATION*POSITION*X SET -10.0 \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$1$Stats$1$Dehighlight$Geom_MaxSize*FUNCTION*Maxsize*WIDTH_X SET 80.0 \0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$1$Stats$3$Dehighlight$Geom_MaxSize*FUNCTION*Maxsize*WIDTH_X SET 80.0 \0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$1$Stats$2*TRANSFORMATION*POSITION*X SET 71.0"
					+ " \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$1$Stats$3*TRANSFORMATION*POSITION*X SET 180.0 \0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$1$Stats$4*TRANSFORMATION*POSITION*X SET 249.0 \0");
			
			Player player = kabaddiservice.getAllPlayer().stream().filter(plyrs -> plyrs.getPlayerId() == playerId).findAny().orElse(null);
			Team team = kabaddiservice.getTeams().stream().filter(tms -> tms.getTeamId() == player.getTeamId()).findAny().orElse(null);
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$1$Stats$3*TRANSFORMATION*POSITION*X SET 170.0 \0");
			
			
			switch (Photo.toUpperCase()) {
			case "WITH_PHOTO":
				if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image$img_Player*TEXTURE*IMAGE SET " +
							photo_path + team.getTeamBadge() + "\\\\" + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				} else {
					if (!new File("\\\\" + config.getIpAddress() + "\\c\\Images\\GIPKL\\Photos\\"
							+ team.getTeamBadge().toUpperCase() + "\\\\" + player.getPhoto() + KabaddiUtil.PNG_EXTENSION).exists()) {
					}
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image$img_Player*TEXTURE*IMAGE SET " +
							"\\\\" + config.getIpAddress() + "\\\\" + local_photo_path
							+ team.getTeamBadge().toUpperCase() + "\\\\"
							+ player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				}
				break;
			case "WITHOUT_PHOTO":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$ImageGrp$Side" + whichSide + "$Select_Image*FUNCTION*Omo*vis_con SET 0\0");
				break;
			}
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Badge$Side" + whichSide + "$img_Badge*TEXTURE*IMAGE SET " +
					logo_path + team.getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_FirstName*GEOM*TEXT SET " +
					player.getFirstname() + "\0");
			
			if(player.getSurname() != null && !player.getSurname().isEmpty()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*ACTIVE SET 1\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET " +
						player.getSurname() + "\0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*ACTIVE SET 0\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_LastName*GEOM*TEXT SET " +
						"" + "\0");
			}
			
			if(playerOfMatchOrNot.equalsIgnoreCase("ALLROUNDER_OF_THE_MATCH")) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " +
						"ALL-ROUNDER OF THE MATCH" + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " +
						"" + "\0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Info$Side" + whichSide + "$txt-Info1*GEOM*TEXT SET " +
						"TONIGHT" + "\0");
				
				if(player.getRole() != null) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " +
							player.getRole().toUpperCase() + "\0");
				}else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$TopLine$Header$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " +
							"" + "\0");
				}
			}
			
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$1$Title*ACTIVE SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$2$Title*ACTIVE SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$3$Title*ACTIVE SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$4$Title*ACTIVE SET 0\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$1$Stats$1$Dehighlight$txt_Title*GEOM*TEXT SET RAIDS\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$1$Stats$2$Dehighlight$txt_Title*GEOM*TEXT SET RAID POINTS\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$1$Stats$3$Dehighlight$txt_Title*GEOM*TEXT SET TACKLES\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
					"$Select_Subline$1$Stats$4$Dehighlight$txt_Title*GEOM*TEXT SET TACKLE POINTS\0");
			
			if(Integer.parseInt(team.getTeamApiId()) == Integer.parseInt(match.getApi_Match().getHomeTeam().getTeamApiId())) {
				for(PlayerStats plyrStat : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
					if(Integer.valueOf(plyrStat.getPlayerId()) == Integer.parseInt(player.getPlayerAPIId())) {
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
								"$Select_Subline$1$Stats$1$Dehighlight$txt_Value*GEOM*TEXT SET " +
								plyrStat.getRaids().get(0).getTotalRaids() + " \0");
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
								"$Select_Subline$1$Stats$2$Dehighlight$txt_Value*GEOM*TEXT SET " +
								plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + " \0");
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
								"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " +
								plyrStat.getTackles().get(0).getTotalTackles() + " \0");
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
								"$Select_Subline$1$Stats$4$Dehighlight$txt_Value*GEOM*TEXT SET " +
								plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + " \0");
					}
				}
			}else if(Integer.parseInt(team.getTeamApiId()) == Integer.parseInt(match.getApi_Match().getAwayTeam().getTeamApiId())) {
				for(PlayerStats plyrStat : match.getApi_Match().getAwayTeamStats().getPlayerStats()) {
					if(Integer.valueOf(plyrStat.getPlayerId()) == Integer.parseInt(player.getPlayerAPIId())) {
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
								"$Select_Subline$1$Stats$1$Dehighlight$txt_Value*GEOM*TEXT SET " +
								plyrStat.getRaids().get(0).getTotalRaids() + " \0");
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
								"$Select_Subline$1$Stats$2$Dehighlight$txt_Value*GEOM*TEXT SET " +
								plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + " \0");
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
								"$Select_Subline$1$Stats$3$Dehighlight$txt_Value*GEOM*TEXT SET " +
								plyrStat.getTackles().get(0).getTotalTackles() + " \0");
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + whichSide +
								"$Select_Subline$1$Stats$4$Dehighlight$txt_Value*GEOM*TEXT SET " +
								plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + " \0");
					}
				}
			}
		}
	}
	
	public void populateLtScoreLine(PrintWriter print_writer,String viz_scene, Match match, String session_selected_broadcaster,List<VariousText> vt,
			int whichSide) throws InterruptedException, IOException, SAXException
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$Select_TopInfo*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			
			if(match.getClock().getMatchHalves().equalsIgnoreCase(KabaddiUtil.FIRST)) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$Select_TopInfo$Top_Info$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
						match.getMatchIdent() + " - 1st HALF" + "\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase(KabaddiUtil.SECOND)) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$Select_TopInfo$Top_Info$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
						match.getMatchIdent() + " - 2nd HALF" + "\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("extra1")) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$Select_TopInfo$Top_Info$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
						match.getMatchIdent() + " - ET 1" + "\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("extra2")) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$Select_TopInfo$Top_Info$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
						match.getMatchIdent() + " - ET 2" + "\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("half")) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$Select_TopInfo$Top_Info$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
						match.getMatchIdent() + " - HALF TIME" + "\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("full")) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$Select_TopInfo$Top_Info$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
						match.getMatchIdent() + " - FULL TIME" + "\0");
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$TopLine$Badge1$Side" + whichSide + "$img_Badge"
					+ "*TEXTURE*IMAGE SET "+ logo_path + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$TopLine$Badge2$Side" + whichSide + "$img_Badge"
					+ "*TEXTURE*IMAGE SET "+ logo_path + match.getAwayTeam().getTeamBadge() + "\0");
			
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$TopLine$Header$Side" + whichSide + "$Team1$txt_FirstName*GEOM*TEXT SET " + 
					match.getHomeTeam().getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$TopLine$Header$Side" + whichSide + "$Team1$txt_LastName*GEOM*TEXT SET " + 
					match.getHomeTeam().getTeamName3() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$TopLine$Header$Side" + whichSide + "$Team2$txt_FirstName*GEOM*TEXT SET " + 
					match.getAwayTeam().getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$TopLine$Header$Side" + whichSide + "$Team2$txt_LastName*GEOM*TEXT SET " + 
					match.getAwayTeam().getTeamName3() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$TopLine$Header$Side" + whichSide + "$Center_Data$txt_Separator*GEOM*TEXT SET " + 
					"-" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$TopLine$Header$Side" + whichSide + "$Center_Data$txt_Score1*GEOM*TEXT SET " + 
					match.getHomeTeamScore() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$TopLine$Header$Side" + whichSide + "$Center_Data$txt_Score2*GEOM*TEXT SET " + 
					match.getAwayTeamScore() + "\0");
			
			
			for(VariousText vartext : vt) {
				if(vartext.getVariousType().equalsIgnoreCase("LtScoreLineFooter") && vartext.getUseThis().toUpperCase().equalsIgnoreCase(KabaddiUtil.YES)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$SubLine$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
							vartext.getVariousText() + "\0");
				}else if(vartext.getVariousType().equalsIgnoreCase("LtScoreLineFooter") && vartext.getUseThis().toUpperCase().equalsIgnoreCase(KabaddiUtil.NO)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$SubLine$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
							"LIVE FROM " + match.getVenueName().toUpperCase() + "\0");
				}
			}
		}
	}
	
	public void populateLtMatchId(PrintWriter print_writer,String viz_scene, Match match, String session_selected_broadcaster,List<VariousText> vt,
			int whichSide) throws InterruptedException, IOException, SAXException
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$Select_TopInfo*FUNCTION*Omo*vis_con SET " + "1" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$Select_TopInfo$Top_Info$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
					match.getMatchIdent() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$TopLine$Badge1$Side" + whichSide + "$img_Badge"
					+ "*TEXTURE*IMAGE SET "+ logo_path + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$TopLine$Badge2$Side" + whichSide + "$img_Badge"
					+ "*TEXTURE*IMAGE SET "+ logo_path + match.getAwayTeam().getTeamBadge() + "\0");
			
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$TopLine$Header$Side" + whichSide + "$Team1$txt_FirstName*GEOM*TEXT SET " + 
					match.getHomeTeam().getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$TopLine$Header$Side" + whichSide + "$Team1$txt_LastName*GEOM*TEXT SET " + 
					match.getHomeTeam().getTeamName3() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$TopLine$Header$Side" + whichSide + "$Team2$txt_FirstName*GEOM*TEXT SET " + 
					match.getAwayTeam().getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$TopLine$Header$Side" + whichSide + "$Team2$txt_LastName*GEOM*TEXT SET " + 
					match.getAwayTeam().getTeamName3() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$TopLine$Header$Side" + whichSide + "$Center_Data$txt_Separator*GEOM*TEXT SET " + 
					"v" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$TopLine$Header$Side" + whichSide + "$Center_Data$txt_Score1*GEOM*TEXT SET " + 
					"" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$TopLine$Header$Side" + whichSide + "$Center_Data$txt_Score2*GEOM*TEXT SET " + 
					"" + "\0");
			
			
			for(VariousText vartext : vt) {
				if(vartext.getVariousType().equalsIgnoreCase("LtMatchIdentFooter") && vartext.getUseThis().toUpperCase().equalsIgnoreCase(KabaddiUtil.YES)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$SubLine$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
							vartext.getVariousText() + "\0");
				}else if(vartext.getVariousType().equalsIgnoreCase("LtMatchIdentFooter") && vartext.getUseThis().toUpperCase().equalsIgnoreCase(KabaddiUtil.NO)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$SubLine$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
							"LIVE FROM " + match.getVenueName().toUpperCase() + "\0");
				}
			}
		}
	}
	
	public void populateLTMatchPromo(PrintWriter print_writer,String viz_scene,String data, Fixture fixture, Match match, String session_selected_broadcaster, 
			List<Ground> ground,int whichSide) 
			throws InterruptedException, IOException, SAXException
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			
			String Date = "";
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$TopLine$Badge1$Side" + whichSide + "$img_Badge"
					+ "*TEXTURE*IMAGE SET "+ logo_path + fixture.getHome_Team().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$TopLine$Badge2$Side" + whichSide + "$img_Badge"
					+ "*TEXTURE*IMAGE SET "+ logo_path + fixture.getAway_Team().getTeamBadge() + "\0");
			
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$TopLine$Header$Side" + whichSide + "$Team1$txt_FirstName*GEOM*TEXT SET " + 
					fixture.getHome_Team().getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$TopLine$Header$Side" + whichSide + "$Team1$txt_LastName*GEOM*TEXT SET " + 
					fixture.getHome_Team().getTeamName3() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$TopLine$Header$Side" + whichSide + "$Team2$txt_FirstName*GEOM*TEXT SET " + 
					fixture.getAway_Team().getTeamName2() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$TopLine$Header$Side" + whichSide + "$Team2$txt_LastName*GEOM*TEXT SET " + 
					fixture.getAway_Team().getTeamName3() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$TopLine$Header$Side" + whichSide + "$Center_Data$txt_Separator*GEOM*TEXT SET " + 
					"v" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$TopLine$Header$Side" + whichSide + "$Center_Data$txt_Score1*GEOM*TEXT SET " + 
					"" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$TopLine$Header$Side" + whichSide + "$Center_Data$txt_Score2*GEOM*TEXT SET " + 
					"" + "\0");
			
			Calendar cal = Calendar.getInstance();
			cal.add(Calendar.DATE, +1);
			Date =  new SimpleDateFormat("dd-MM-yyyy").format(cal.getTime());
			if(fixture.getDate().equalsIgnoreCase(Date)) {

				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$Select_TopInfo*FUNCTION*Omo*vis_con SET " + "1" + "\0");
				
				switch (data.toUpperCase()) {
				case "WITH_TIME":
					if(fixture.getMatchfilename().contains("FINAL")){
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$Select_TopInfo$Top_Info$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
								fixture.getMatchfilename() + " - " + " TOMORROW - " + "AT " + fixture.getTime() + "\0");
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$Select_TopInfo$Top_Info$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
								(fixture.getCategory().equalsIgnoreCase("MEN") ? "MEN'S - " : "WOMEN'S - ") + (fixture.getMatchnumber() <= 30 ? 
										"MATCH " + KabaddiFunctions.mapNumber(fixture.getMatchnumber()) : fixture.getMatchfilename()) + " - " 
										+ " TOMORROW - " + "AT " + fixture.getTime() + "\0");
					}
					break;
				case "WITHOUT_TIME":
					if(fixture.getMatchfilename().contains("FINAL")){
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$Select_TopInfo$Top_Info$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
								fixture.getMatchfilename() + " - " + " TOMORROW" + "\0");
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$Select_TopInfo$Top_Info$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
								(fixture.getCategory().equalsIgnoreCase("MEN") ? "MEN'S - " : "WOMEN'S - ") + (fixture.getMatchnumber() <= 30 ? 
										"MATCH " + KabaddiFunctions.mapNumber(fixture.getMatchnumber()) : fixture.getMatchfilename()) + " - " 
										+ " TOMORROW" + "\0");
					}
					break;
				}
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$SubLine$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
						"LIVE FROM " + ground.get(fixture.getVenue()-1).getFullname() + "\0");
				
			}else {
				cal.add(Calendar.DATE, -1);
				Date =  new SimpleDateFormat("dd-MM-yyyy").format(cal.getTime());
				if(fixture.getDate().equalsIgnoreCase(Date)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$Select_TopInfo*FUNCTION*Omo*vis_con SET " + "1" + "\0");
					switch (data.toUpperCase()) {
					case "WITH_TIME":
						if(fixture.getMatchfilename().contains("FINAL")){
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$Select_TopInfo$Top_Info$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
									fixture.getMatchfilename() + " - " + " COMING UP AT " + fixture.getTime() + "\0");
						}else {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$Select_TopInfo$Top_Info$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
									(fixture.getCategory().equalsIgnoreCase("MEN") ? "MEN'S - " : "WOMEN'S - ") + (fixture.getMatchnumber() <= 30 ? 
											"MATCH " + KabaddiFunctions.mapNumber(fixture.getMatchnumber()) : fixture.getMatchfilename()) + " - " 
											+ " COMING UP AT " + fixture.getTime() + "\0");
						}
						break;
					case "WITHOUT_TIME":
						if(fixture.getMatchfilename().contains("FINAL")){
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$Select_TopInfo$Top_Info$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
									fixture.getMatchfilename() + " - " + " COMING UP NEXT" + "\0");
						}else {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$Select_TopInfo$Top_Info$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
									(fixture.getCategory().equalsIgnoreCase("MEN") ? "MEN'S - " : "WOMEN'S - ") + (fixture.getMatchnumber() <= 30 ? 
											"MATCH " + KabaddiFunctions.mapNumber(fixture.getMatchnumber()) : fixture.getMatchfilename()) + " - " 
											+ " COMING UP NEXT" + "\0");
						}
						break;
					}
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$SubLine$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
							"LIVE FROM " + ground.get(fixture.getVenue()-1).getFullname() + "\0");
				}else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$Select_TopInfo*FUNCTION*Omo*vis_con SET " + "1" + "\0");
					switch (data.toUpperCase()) {
					case "WITH_TIME":
						if(fixture.getMatchfilename().contains("FINAL")){
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$Select_TopInfo$Top_Info$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
									fixture.getMatchfilename() + " - " + KabaddiFunctions.ordinal(Integer.valueOf(fixture.getDate().split("-")[0].replaceFirst("0", ""))) + " " + 
									Month.of(Integer.valueOf(fixture.getDate().split("-")[1])) + " AT " + fixture.getTime() + "\0");
						}else {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$Select_TopInfo$Top_Info$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
									(fixture.getCategory().equalsIgnoreCase("MEN") ? "MEN'S - " : "WOMEN'S - ") + (fixture.getMatchnumber() <= 30 ? 
											"MATCH " + KabaddiFunctions.mapNumber(fixture.getMatchnumber()) : fixture.getMatchfilename()) + " - " 
											+ KabaddiFunctions.ordinal(Integer.valueOf(fixture.getDate().split("-")[0].replaceFirst("0", ""))) + " " + 
											Month.of(Integer.valueOf(fixture.getDate().split("-")[1])) + " AT " + fixture.getTime() + "\0");
						}
						break;
					case "WITHOUT_TIME":
						if(fixture.getMatchfilename().contains("FINAL")){
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$Select_TopInfo$Top_Info$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
									fixture.getMatchfilename() + " - " + KabaddiFunctions.ordinal(Integer.valueOf(fixture.getDate().split("-")[0].replaceFirst("0", ""))) + " " + 
									Month.of(Integer.valueOf(fixture.getDate().split("-")[1])) + "\0");
						}else {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$Select_TopInfo$Top_Info$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
									(fixture.getCategory().equalsIgnoreCase("MEN") ? "MEN'S - " : "WOMEN'S - ") + (fixture.getMatchnumber() <= 30 ? 
											"MATCH " + KabaddiFunctions.mapNumber(fixture.getMatchnumber()) : fixture.getMatchfilename()) + " - " 
											+ KabaddiFunctions.ordinal(Integer.valueOf(fixture.getDate().split("-")[0].replaceFirst("0", ""))) + " " + 
											Month.of(Integer.valueOf(fixture.getDate().split("-")[1])) + "\0");
						}
						break;
					}
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$SubLine$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
							"LIVE FROM " + ground.get(fixture.getVenue()-1).getFullname() + "\0");
				}
			}
		}
	}
	
	public void setPositionOfLT(PrintWriter print_writer,String whatToProcess,int WhichSide,int subline)
	{
		String LT_Position_1 = "",LT_Position_2 = "",ltWhichContainer = "";
		
		switch (subline) {
		case 0:
			LT_Position_1 = "-15.0";
			LT_Position_2 = "10.00";
			break;
		case 1:
			LT_Position_1 = "0.00";
			LT_Position_2 = "45.00";
			break;
		case 2:
			LT_Position_1 = "20.00";
			LT_Position_2 = "85.00";
			break;
		case 3:
			LT_Position_1 = "40.80";
			LT_Position_2 = "125.00";
			break;
		case 4:
			LT_Position_1 = "60.00";
			LT_Position_2 = "165.00";
			
			break;	
		}
		ltWhichContainer = "$All_LowerThirds";
		if(WhichSide == 1) {
			//DYNAMIC
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*" + ltWhichContainer + "$Overall_Position_Y_In_Out*ANIMATION*KEY*$PosY_In*VALUE*Y SET " +
					LT_Position_1 + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*" + ltWhichContainer + "$Overall_Position_Y_In_Out*ANIMATION*KEY*$PosY_Change1*VALUE*Y SET " +
					LT_Position_1 + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*" + ltWhichContainer + "$Overall_Position_Y_In_Out$SubLine$Out$Geom_InfoBase*ANIMATION*KEY*$Base_In*VALUE SET " +
					LT_Position_2 + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*" + ltWhichContainer + "$Overall_Position_Y_In_Out$SubLine$Out$noname$Geom_InfoBase*ANIMATION*KEY*$Base_In*VALUE SET " +
					LT_Position_2 + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*" + ltWhichContainer + "$Overall_Position_Y_In_Out$SubLine$Out$Geom_InfoBase*ANIMATION*KEY*$Base_Change1*VALUE SET " +
					LT_Position_2 + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*" + ltWhichContainer + "$Overall_Position_Y_In_Out$SubLine$Out$noname$Geom_InfoBase*ANIMATION*KEY*$Base_Change1*VALUE SET " +
					LT_Position_2 + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*" + ltWhichContainer + "$Overall_Position_Y_In_Out*ANIMATION*KEY*$PosY_Change2*VALUE*Y SET " +
					LT_Position_1 + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*" + ltWhichContainer + "$Overall_Position_Y_In_Out$SubLine$Out$Geom_InfoBase*ANIMATION*KEY*$Base_Change2*VALUE SET " +
					LT_Position_2 + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*" + ltWhichContainer + "$Overall_Position_Y_In_Out$SubLine$Out$noname$Geom_InfoBase*ANIMATION*KEY*$Base_Change2*VALUE SET " +
					LT_Position_2 + "\0");
			
		}else if(WhichSide == 2) {
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*" + ltWhichContainer + "$Overall_Position_Y_In_Out*ANIMATION*KEY*$PosY_Change2*VALUE*Y SET " +
					LT_Position_1 + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*" + ltWhichContainer + "$Overall_Position_Y_In_Out$SubLine$Out$Geom_InfoBase*ANIMATION*KEY*$Base_Change2*VALUE SET " +
					LT_Position_2 + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*" + ltWhichContainer + "$Overall_Position_Y_In_Out$SubLine$Out$noname$Geom_InfoBase*ANIMATION*KEY*$Base_Change2*VALUE SET " +
					LT_Position_2 + "\0");
		}
		
		if(scorebug.isScorebug_on_screen() == true || scorebug.isScorebug_ident_on_screen() == true) {
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$Position_With_Infobar*TRANSFORMATION*POSITION*Y SET 60.0 \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_LeaderBoard$Position_With_Infobar*TRANSFORMATION*POSITION*Y SET 60.0 \0");

			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Flare$Position_With_Infobar*TRANSFORMATION*POSITION*Y SET 60.0 \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$Position_With_Infobar*TRANSFORMATION*POSITION*Y SET 60.0 \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Last_5_raids$Position_With_Infobar*TRANSFORMATION*POSITION*Y SET 60.0 \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Mini_Standings$Position_With_Infobar*TRANSFORMATION*POSITION*Y SET 60.0 \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_SuperPoints$Position_With_Infobar*TRANSFORMATION*POSITION*Y SET 60.0 \0");
		}else {
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_LeaderBoard$Position_With_Infobar*TRANSFORMATION*POSITION*Y SET 0.0 \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$Position_With_Infobar*TRANSFORMATION*POSITION*Y SET 0.0 \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Flare$Position_With_Infobar*TRANSFORMATION*POSITION*Y SET 0.0 \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Ident$Position_With_Infobar*TRANSFORMATION*POSITION*Y SET 0.0 \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_Last_5_raids$Position_With_Infobar*TRANSFORMATION*POSITION*Y SET 0.0 \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Mini_Standings$Position_With_Infobar*TRANSFORMATION*POSITION*Y SET 0.0 \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$Lt_SuperPoints$Position_With_Infobar*TRANSFORMATION*POSITION*Y SET 0.0 \0");
		}
	}
	
	public void HideAndShowL3rdSubStrapContainers(PrintWriter print_writer,int WhichSide)
	{
		if(WhichSide == 1) {
			containerName = "$Change_Out";
		}else if(WhichSide == 2) {
			containerName = "$Change_Out";
		}
				
		//Show number of sublines
		for(int i=1; i<=10; i++) {
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
					"$Select_Subline$1$Stat$" + lowerThird.getHighlight_Dehighlight() + "$fig_" + i + "*ACTIVE SET 0 \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
					"$Select_Subline$2$Stat$" + lowerThird.getHighlight_Dehighlight() + "$fig_" + i + "*ACTIVE SET 0 \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
					"$Select_Subline$3$Stat$" + lowerThird.getHighlight_Dehighlight() + "$fig_" + i + "*ACTIVE SET 0 \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
					"$Select_Subline$4$Stat$" + lowerThird.getHighlight_Dehighlight() + "$fig_" + i + "*ACTIVE SET 0 \0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
					containerName + "$Select_Subline$2$Stat$" + lowerThird.getHighlight_Dehighlight() + "$fig_" + i + "*FUNCTION*Maxsize*DEFAULT_SCALE_X SET 0.28\0");
		}
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
				"$Select_Subline*FUNCTION*Omo*vis_con SET " + lowerThird.getNumberOfSubLines() + "\0");
		
		if(lowerThird.getNumberOfSubLines() == 4) {
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
					"$Select_Subline$2$Stat*ACTIVE SET 1 \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
					"$Select_Subline$3$Stat*ACTIVE SET 1 \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
					"$Select_Subline$4$Stat*ACTIVE SET 1 \0");
		}else if(lowerThird.getNumberOfSubLines() == 3) {
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
					"$Select_Subline$2$Stat*ACTIVE SET 1 \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
					"$Select_Subline$3$Stat*ACTIVE SET 1 \0");
		}else if(lowerThird.getNumberOfSubLines() == 2) {
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
					"$Select_Subline$2$Stat*ACTIVE SET 1 \0");
		}
		
		for(int iSubLine = 1; iSubLine <= lowerThird.getNumberOfSubLines(); iSubLine++) {
			
			//HIDE AND SHOW TITLE
			if(lowerThird.getTitlesText() != 0) {
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide + "$Select_Subline$1$Title$Select_Highlight*FUNCTION*Omo*vis_con SET 0\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
						"$Select_Subline$"+ iSubLine + "$Title*ACTIVE SET 1 \0");
				
				for(int iTitle = 1; iTitle <= lowerThird.getTitlesText(); iTitle++) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
							"$Select_Subline$"+ iSubLine + "$Title$" + lowerThird.getHighlight_Dehighlight() + "$txt_" + iTitle + "*ACTIVE SET 1 \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
							"$Select_Subline$"+ iSubLine + "$Title$" + lowerThird.getHighlight_Dehighlight() + "$txt_" + iTitle + "*TRANSFORMATION*POSITION*X SET " +
							lowerThird.getPosition()[iTitle-1] + " \0");
				}
				//Hide number of Titles on each strap
				for(int iTitle = lowerThird.getTitlesText() + 1; iTitle <= 10; iTitle++) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
							"$Select_Subline$"+ iSubLine + "$Title$" + lowerThird.getHighlight_Dehighlight() + "$txt_" + iTitle + "*ACTIVE SET 0 \0");
				}
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
						"$Select_Subline$"+ iSubLine + "$Title*ACTIVE SET 0 \0");
			}
			
			System.out.println("lowerThird.getStatText() = " + lowerThird.getTextStat());
			// HIDE AND SHOW STAT
			if(lowerThird.getTextStat() != 0) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
						"$Select_Subline$2$Stat$Select_Highlight*FUNCTION*Omo*vis_con SET 0\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
						"$Select_Subline$"+ iSubLine + "$Stat*ACTIVE SET 1 \0");
				for(int iStats = 1; iStats <= lowerThird.getTextStat(); iStats++) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
							"$Select_Subline$"+ iSubLine + "$Stat$" + lowerThird.getHighlight_Dehighlight() + "$fig_" + iStats + "*ACTIVE SET 1 \0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
							"$Select_Subline$"+ iSubLine + "$Stat$" + lowerThird.getHighlight_Dehighlight() + "$fig_" + iStats + "*TRANSFORMATION*POSITION*X SET " +
							lowerThird.getPosition()[iStats-1] + " \0");
				}
				//Hide number of Titles on each strap
				for(int iStats = lowerThird.getTextStat() + 1; iStats <= 10; iStats++) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
							"$Select_Subline$"+ iSubLine + "$Stat$" + lowerThird.getHighlight_Dehighlight() + "$fig_" + iStats + "*ACTIVE SET 0 \0");
				}
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
						"$Select_Subline$"+ iSubLine + "$Stat*ACTIVE SET 0 \0");
			}
			
			// HIDE AND SHOW STATS
			if(lowerThird.getStatsText() != 0) {
//				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
//						"$Select_Subline$1$Stats$1*TRANSFORMATION*POSITION*X SET 0.0 \0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
						"$Select_Subline$1$Stats$2$Dehighlight$Geom_MaxSize*FUNCTION*Maxsize*DEFAULT_SCALE_X SET 1.0 \0");
				
//				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
//						"$Select_Subline$1$Stats*TRANSFORMATION*POSITION*X SET 0.0 \0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
						"$Select_Subline$"+ iSubLine + "$Stats*ACTIVE SET 1 \0");
				for(int iStats = 1; iStats <= lowerThird.getStatsText(); iStats++) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
							"$Select_Subline$"+ iSubLine + "$Stats$" + iStats + "*ACTIVE SET 1 \0");
					
//					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
//							"$Select_Subline$"+ iSubLine + "$Stat$" + iStats + "$" + lowerThird.getHighlight_Dehighlight() + "*TRANSFORMATION*POSITION*X SET " +
//							lowerThird.getPosition()[iStats-1] + " \0");
				}
				//Hide number of Titles on each strap
				for(int iStats = lowerThird.getStatsText() + 1; iStats <= 4; iStats++) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
							"$Select_Subline$"+ iSubLine + "$Stats$" + iStats + "*ACTIVE SET 0 \0");
				}
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
						"$Select_Subline$"+ iSubLine + "$Stats*ACTIVE SET 0 \0");
			}
			
			//Show Left on each strap
			if(lowerThird.getLeftText() != 0 &&  lowerThird.getLeftText() > 0) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
						"$Select_Subline$"+ iSubLine + "$Left*ACTIVE SET 1 \0");
			} else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
						"$Select_Subline$"+ iSubLine + "$Left*ACTIVE SET 0 \0");
			}
			//Show Right on each strap
			if(lowerThird.getRightText() != 0 && lowerThird.getRightText() > 0) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
						"$Select_Subline$"+ iSubLine + "$Right*ACTIVE SET 1 \0");
				if(lowerThird.getPosition() != null && lowerThird.getPosition().length > 0) {
					for(int iTitle = 1; iTitle <= lowerThird.getRightText(); iTitle++) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
								"$Select_Subline$" + iTitle + "$Right*ACTIVE SET 1 \0");
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
								"$Select_Subline$" + iTitle + "$Right*TRANSFORMATION*POSITION*X SET " +
								lowerThird.getPosition()[0] + " \0");
					}
				}
			} else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$All_LowerThirds$SubLine$Side" + WhichSide +
						"$Select_Subline$" + iSubLine + "$Right*ACTIVE SET 0 \0");
			}
		}
	}
	
	public void ChangeOnGraphic(PrintWriter print_writer, String whichGraphic, String Command, int which_side) throws InterruptedException {
		switch (Command.toUpperCase()) {
		case "IN":
			switch (whichGraphic.toUpperCase()) {
			case "FF_HOME_PLAYERPROFILE": case "FF_AWAY_PLAYERPROFILE": case "FF_TEAM_LINEUP":
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*Change_FullFrame$Base START\0");
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*Change_FullFrame$Header START\0");
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*Change_FullFrame$SubHeader START\0");
				
				switch (whichGraphic.toUpperCase()) {
				case "FF_HOME_PLAYERPROFILE": case "FF_AWAY_PLAYERPROFILE": 
					print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*Change_FullFrame$Profile START\0");
					break;
				case "FF_TEAM_LINEUP":
					print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*Change_FullFrame$Team START\0");
					break;
				}
				break;
			case "POINTS_TABLE":
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*Change$Header START\0");
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*Change$Standings START\0");
				break;
			case "FF_SQUAD":
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*Change$Header START\0");
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*Change$Squad START\0");
				break;
			case "FF_TACTICAL":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Change_Tactical START\0");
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
			}
			
			TimeUnit.MILLISECONDS.sleep(500);
			break;
		case "CHANGE_ON":
			switch (whichGraphic.toUpperCase()) {
			case "FF_HOME_PLAYERPROFILE": case "FF_AWAY_PLAYERPROFILE": case "FF_TEAM_LINEUP":
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*Change_FullFrame$Base SHOW 0.0\0");
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*Change_FullFrame$Header SHOW 0.0\0");
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*Change_FullFrame$SubHeader SHOW 0.0\0");
				switch (whichGraphic.toUpperCase()) {
				case "FF_HOME_PLAYERPROFILE": case "FF_AWAY_PLAYERPROFILE": 
					print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*Change_FullFrame$Profile SHOW 0.0\0");
					break;
				case "FF_TEAM_LINEUP":
					print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*Change_FullFrame$Team SHOW 0.0\0");
					break;
				}
				break;
			case "POINTS_TABLE":
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*Change$Header START\0");
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*Change$Standings START\0");
				break;
			case "FF_SQUAD":
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*Change$Header SHOW 0.0\0");
				print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*Change$Squad SHOW 0.0\0");
				break;
			case "FF_TACTICAL":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Change_Tactical SHOW 0.0\0");
				break;
			
			case "L3MATCHID":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*LTDataIn SHOW 2.000 \0");
				break;
			case "PLAYER_LAST_FIVE_RAID_IN_MATCH":
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Last_5_Raids$Essentials SHOW 1.400 \0");
				TimeUnit.MILLISECONDS.sleep(500);
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Last_5_RaidsChange SHOW 0.0 \0");
				
				break;
			case "LT-LEADERBOARD": case "LT_TODAY_TOP_PERFORMER":
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LeaderBoard$Essentials SHOW 1.400 \0");
				TimeUnit.MILLISECONDS.sleep(500);
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_LeaderBoardChange SHOW 0.0 \0");
				break;
			case "NAMESUPER_PLAYER_HOME": case "NAMESUPER_PLAYER_AWAY": case "NAMESUPER_DB": case "PLAYER_TACKLE_IN_MATCH":
			case "PLAYER_RAID_IN_MATCH": case "PLAYER_ALL_ROUND_IN_MATCH": case "LT_GRAPHICS": case "STAFF":
			case "NAMESUPER_CARD":	case "THIS_SERIES_STATS_HOME": case "THIS_SERIES_SUPER_RAIDS_TACKLES":
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Lower_Third$Essentials SHOW 1.400 \0");
				TimeUnit.MILLISECONDS.sleep(500);
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_LtChange SHOW 0.0 \0");
				break;
			case "LT-MATCHID": case "LT_MATCH_PROMO": case "LT-SCORELINE":
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LT_Ident$Essentials SHOW 1.400 \0");
				TimeUnit.MILLISECONDS.sleep(500);
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LT_IdentChange SHOW 0.0 \0");
				break;	
			}
			break;
		}
	}
	
	public void populateAnimation(PrintWriter print_writer, Match match, String session_selected_broadcaster,
			String graphic_OnScreen, String whichgraphic, KabaddiService kabaddiService,Configurations config,List<PlayerPreMatchData> pastAndCurrMatchData)
			throws InterruptedException, JAXBException, NumberFormatException, IOException, SAXException {
		switch (whichgraphic.toUpperCase()) {
		case "FF_HOME_PLAYERPROFILE": case "FF_AWAY_PLAYERPROFILE":
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			TimeUnit.MILLISECONDS.sleep(1000);
			
			populateFFPlayerProfile(print_writer,pastAndCurrMatchData,data.split(",")[0], Integer.valueOf(data.split(",")[1]), data.split(",")[2], data.split(",")[3], match, 
					config, 1, kabaddiService);
			
			TimeUnit.MILLISECONDS.sleep(2000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
		case "POINTS_TABLE":
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			TimeUnit.MILLISECONDS.sleep(1000);
			
			populatePointsTable(print_writer, data.split(",")[0], data.split(",")[1], data.split(",")[2], leagueTable.getLeagueTeams(), 
					match, kabaddiService, which_side);
			
			TimeUnit.MILLISECONDS.sleep(1000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
		case "FF_SQUAD":
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			TimeUnit.MILLISECONDS.sleep(1000);
			
			populateFFSquad(print_writer,data.split(",")[0],Integer.valueOf(data.split(",")[1]) ,data.split(",")[2], match, config, 1, kabaddiService);
			
			TimeUnit.MILLISECONDS.sleep(1000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
			
		case "FF_TACTICAL":
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			TimeUnit.MILLISECONDS.sleep(1000);
			
			populateFFTactical(print_writer, data.split(",")[0], match, config, 1, kabaddiService);
			
			TimeUnit.MILLISECONDS.sleep(3000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
			
		case "FF_TEAM_LINEUP":
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			TimeUnit.MILLISECONDS.sleep(1000);
			
			populateFFTeamLineUp(print_writer,data.split(",")[0], data.split(",")[2], match, config, 1, kabaddiService);
			
			TimeUnit.MILLISECONDS.sleep(1000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
		case "PLAYER_LAST_FIVE_RAID_IN_MATCH":
			which_graphics_onscreen = "PLAYER_LAST_FIVE_RAID_IN_MATCH";
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			
			TimeUnit.MILLISECONDS.sleep(1000);
			
			setPositionOfLT(print_writer, "", 1, 1);
			
			populateLastFiveRaids(print_writer,Integer.valueOf(data.split(",")[1]),data.split(",")[2], kabaddiService.getAllPlayer(), match,
					session_selected_broadcaster,kabaddiService,config, 1);
			
			TimeUnit.MILLISECONDS.sleep(2000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			
			break;
		case "NAMESUPER_DB":
			which_graphics_onscreen = "NAMESUPER_DB";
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
		case "LT_TODAY_TOP_PERFORMER":
			which_graphics_onscreen = "LT_TODAY_TOP_PERFORMER";
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			TimeUnit.MILLISECONDS.sleep(1800);
			populateLtTodayTopPerformer(print_writer,data.split(",")[0],data.split(",")[1], match, kabaddiService, config, 1);
			
			TimeUnit.MILLISECONDS.sleep(2000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
		case "LT-LEADERBOARD":
			which_graphics_onscreen = "LT-LEADERBOARD";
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
			
			populateThisSeriesStats(print_writer,pastAndCurrMatchData, data.split(",")[0], Integer.valueOf(data.split(",")[1]),
					data.split(",")[2],data.split(",")[3], match, session_selected_broadcaster, kabaddiService, config, "POPULATE-L3-THIS_SERIES_SUPER_RAIDS_TACKLES", 1);
			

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
			
			populatePlayerTackle(print_writer, data.split(",")[0],
					Integer.valueOf(data.split(",")[1]), data.split(",")[2],data.split(",")[3], kabaddiService.getAllPlayer(), match,
					session_selected_broadcaster,kabaddiService,config, 1);
			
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
			
			populatePlayerRaid(print_writer, data.split(",")[0],
					Integer.valueOf(data.split(",")[1]),data.split(",")[2],data.split(",")[3], kabaddiService.getAllPlayer(), match,
					session_selected_broadcaster,kabaddiService,config, 1);
			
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
			
			populatePlayerAllRound(print_writer, data.split(",")[0],
					Integer.valueOf(data.split(",")[1]), data.split(",")[2],data.split(",")[3], kabaddiService.getAllPlayer(), match,
					session_selected_broadcaster,kabaddiService,config, 1);
			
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
			
			populateNameSuperCard(print_writer, Integer.valueOf(data.split(",")[1]), data.split(",")[2], 
					Integer.valueOf(data.split(",")[3]),data.split(",")[4], match, session_selected_broadcaster,kabaddiService,1,config);
			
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
	        	pos[1] = String.valueOf(97);
	        	pos[2] = String.valueOf(177);
	        	pos[3] = String.valueOf(249);
	        	pos[4] = String.valueOf(311);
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
	public void processScoreBugPreview(String whichgraphic, PrintWriter print_writer, int whichside, Configurations config)
	{
		String previewCommands = "";
		System.out.println(whichside +" : "+which_graphics_onscreen);
		switch (config.getBroadcaster().toUpperCase()) {
		case KabaddiUtil.GIPKL:

			if(scorebug.isScorebug_timer_on_screen() == true) {
				previewCommands += "anim_Infobar$TImer 0.00 ";
			}else if(scorebug.isScorebug_timer_on_screen() == false) {
				previewCommands += "anim_Infobar$TImer 0.500 ";
			}
			
			if(scorebug.isScorebug_team_fullname_on_screen() == true) {
				previewCommands += "anim_Infobar$FullName$Left 0.500 anim_Infobar$FullName$Right 0.500 ";
			}
			
			if(scorebug.isScorebug_ident_on_screen() == true) {
				previewCommands += "anim_Infobar$Ident_To_Normal 1.300 anim_Infobar$In_Out 1.520 ";
			}
			previewCommands += "anim_Infobar$In_Out$Normal 2.020 anim_Infobar$In_Out$Normal$In 1.000 ";
			
			if(whichside == 1) {
				switch(whichgraphic.toUpperCase()) {
				case "POPULATE-RAIDER_STATS":case "POPULATE-SCOREBUG":case "POPULATE-INFOBAR-H2H":case "POPULATE-INFOBAR-PB":
				case "POPULATE-INFOBAR-AWAY_TIME_OUT": case "POPULATE-INFOBAR-FREETEXT":
				case "POPULATE-INFOBAR-HOME_DEFENDER":case "POPULATE-INFOBAR-AWAY_DEFENDER":case "POPULATE-INFOBAR-HOME_TIME_OUT":
					switch(whichgraphic) {
					case "POPULATE-RAIDER_STATS":
							if(scorebug.getScorebug_which_team_raid().equalsIgnoreCase(KabaddiUtil.HOME)) {
								previewCommands += "anim_Infobar$PlayerStat$In_Out$Team1 0.500 anim_Infobar$PlayerStat$In_Out$Team1$In 0.500 ";
							}else if(scorebug.getScorebug_which_team_raid().equalsIgnoreCase(KabaddiUtil.AWAY)) {
								previewCommands += "anim_Infobar$PlayerStat$In_Out$Team2 0.500 anim_Infobar$PlayerStat$In_Out$Team2$In 0.500 ";
							}
							break;
						case "POPULATE-INFOBAR-H2H":
							if(scorebug.getScorebug_PointBreak() != null && !scorebug.getScorebug_PointBreak().isEmpty()) {
								if(scorebug.getScorebug_PointBreak().equalsIgnoreCase(KabaddiUtil.HOME)) {
									previewCommands += "anim_Infobar$TeamStat$In_Out$Team1 0.0 anim_Infobar$TeamStat$In_Out$Team1$In 0.0 ";
								}else if(scorebug.getScorebug_PointBreak().equalsIgnoreCase(KabaddiUtil.AWAY)) {
									previewCommands += "anim_Infobar$TeamStat$In_Out$Team1 0.0 anim_Infobar$TeamStat$In_Out$Team2$In 0.0 ";
								}
							}
							else if(scorebug.getScorebug_freetext() != null && !scorebug.getScorebug_freetext().isEmpty()) {
								previewCommands += "anim_Infobar$FreeText$In_Out 0.0 anim_Infobar$FreeText$In_Out$In 0.0 ";
							}
							else if(scorebug.getScorebug_Defender() != null && !scorebug.getScorebug_Defender().isEmpty()) {
								if(scorebug.getScorebug_PointBreak().equalsIgnoreCase(KabaddiUtil.HOME)) {
									previewCommands += "anim_Infobar$DefenderStat$In_Out$Team1 0.0 anim_Infobar$DefenderStat$In_Out$Team1$In 0.0 ";
								}else if(scorebug.getScorebug_PointBreak().equalsIgnoreCase(KabaddiUtil.AWAY)) {
									previewCommands += "anim_Infobar$DefenderStat$In_Out$Team1 0.0 anim_Infobar$DefenderStat$In_Out$Team2$In 0.0 ";
								}
							}
							else if(scorebug.isScorebug_home_time_out_on_screen() == true){
								previewCommands += "anim_Infobar$DefenderStat$TimeOffCourt$Team1 0.0 anim_Infobar$TimeOffCourt$In_Out$Team1$In 0.0 ";
							}
							else if(scorebug.isScorebug_away_time_out_on_screen() == true){
								previewCommands += "anim_Infobar$DefenderStat$TimeOffCourt$Team2 0.0 anim_Infobar$TimeOffCourt$In_Out$Team2$In 0.0 ";
							}
							
							previewCommands += "anim_Infobar$HeadToHead$In_Out 0.500 anim_Infobar$HeadToHead$In_Out$In 0.500 ";
							break;
						case "POPULATE-INFOBAR-FREETEXT":
							if(scorebug.getScorebug_h2h() != null && !scorebug.getScorebug_h2h().isEmpty()) {
								previewCommands += "anim_Infobar$HeadToHead$In_Out 0.0 anim_Infobar$HeadToHead$In_Out$In 0.0 ";
							}
							else if(scorebug.getScorebug_PointBreak() != null && !scorebug.getScorebug_PointBreak().isEmpty()) {
								if(scorebug.getScorebug_PointBreak().equalsIgnoreCase(KabaddiUtil.HOME)) {
									previewCommands += "anim_Infobar$TeamStat$In_Out$Team1 0.0 anim_Infobar$TeamStat$In_Out$Team1$In 0.0 ";
								}else if(scorebug.getScorebug_PointBreak().equalsIgnoreCase(KabaddiUtil.AWAY)) {
									previewCommands += "anim_Infobar$TeamStat$In_Out$Team1 0.0 anim_Infobar$TeamStat$In_Out$Team2$In 0.0 ";
								}
							}
							else if(scorebug.getScorebug_Defender() != null && !scorebug.getScorebug_Defender().isEmpty()) {
								if(scorebug.getScorebug_PointBreak().equalsIgnoreCase(KabaddiUtil.HOME)) {
									previewCommands += "anim_Infobar$DefenderStat$In_Out$Team1 0.0 anim_Infobar$DefenderStat$In_Out$Team1$In 0.0 ";
								}else if(scorebug.getScorebug_PointBreak().equalsIgnoreCase(KabaddiUtil.AWAY)) {
									previewCommands += "anim_Infobar$DefenderStat$In_Out$Team1 0.0 anim_Infobar$DefenderStat$In_Out$Team2$In 0.0 ";
								}
							}
							else if(scorebug.isScorebug_home_time_out_on_screen() == true){
								previewCommands += "anim_Infobar$DefenderStat$TimeOffCourt$Team1 0.0 anim_Infobar$TimeOffCourt$In_Out$Team1$In 0.0 ";
							}
							else if(scorebug.isScorebug_away_time_out_on_screen() == true){
								previewCommands += "anim_Infobar$DefenderStat$TimeOffCourt$Team2 0.0 anim_Infobar$TimeOffCourt$In_Out$Team2$In 0.0 ";
							}

							previewCommands += "anim_Infobar$FreeText$In_Out 0.500 anim_Infobar$FreeText$In_Out$In 0.500 ";
							break;
						
						case "POPULATE-INFOBAR-PB":
							if(scorebug.getScorebug_h2h() != null && !scorebug.getScorebug_h2h().isEmpty()) {
								previewCommands += "anim_Infobar$HeadToHead$In_Out 0.0 anim_Infobar$HeadToHead$In_Out$In 0.0 ";
							}
							else if(scorebug.getScorebug_freetext() != null && !scorebug.getScorebug_freetext().isEmpty()) {
								previewCommands += "anim_Infobar$FreeText$In_Out 0.0 anim_Infobar$FreeText$In_Out$In 0.0 ";
							}
							else if(scorebug.getScorebug_Defender() != null && !scorebug.getScorebug_Defender().isEmpty()) {
								if(scorebug.getScorebug_PointBreak().equalsIgnoreCase(KabaddiUtil.HOME)) {
									previewCommands += "anim_Infobar$DefenderStat$In_Out$Team1 0.0 anim_Infobar$DefenderStat$In_Out$Team1$In 0.0 ";
								}else if(scorebug.getScorebug_PointBreak().equalsIgnoreCase(KabaddiUtil.AWAY)) {
									previewCommands += "anim_Infobar$DefenderStat$In_Out$Team1 0.0 anim_Infobar$DefenderStat$In_Out$Team2$In 0.0 ";
								}
							}
							else if(scorebug.isScorebug_home_time_out_on_screen() == true){
								previewCommands += "anim_Infobar$DefenderStat$TimeOffCourt$Team1 0.0 anim_Infobar$TimeOffCourt$In_Out$Team1$In 0.0 ";
							}
							else if(scorebug.isScorebug_away_time_out_on_screen() == true){
								previewCommands += "anim_Infobar$DefenderStat$TimeOffCourt$Team2 0.0 anim_Infobar$TimeOffCourt$In_Out$Team2$In 0.0 ";
							}
							
							
							if(scorebug.getScorebug_PointBreak().equalsIgnoreCase(KabaddiUtil.HOME)) {
								previewCommands += "anim_Infobar$TeamStat$In_Out$Team2 0.00 anim_Infobar$TeamStat$In_Out$Team2$In 0.00 "
										+ "anim_Infobar$TeamStat$In_Out$Team1 0.500 anim_Infobar$TeamStat$In_Out$Team1$In 0.500";
							}else if(scorebug.getScorebug_PointBreak().equalsIgnoreCase(KabaddiUtil.AWAY)) {
								previewCommands += "anim_Infobar$TeamStat$In_Out$Team1 0.00 anim_Infobar$TeamStat$In_Out$Team1$In 0.00 "
										+ "anim_Infobar$TeamStat$In_Out$Team2 0.500 anim_Infobar$TeamStat$In_Out$Team2$In 0.500 ";
							}
							break;
						case "POPULATE-INFOBAR-HOME_DEFENDER":case "POPULATE-INFOBAR-AWAY_DEFENDER":
							if(scorebug.getScorebug_h2h() != null && !scorebug.getScorebug_h2h().isEmpty()) {
								previewCommands += "anim_Infobar$HeadToHead$In_Out 0.0 anim_Infobar$HeadToHead$In_Out$In 0.0 ";
							}
							else if(scorebug.getScorebug_PointBreak() != null && !scorebug.getScorebug_PointBreak().isEmpty()) {
								if(scorebug.getScorebug_PointBreak().equalsIgnoreCase(KabaddiUtil.HOME)) {
									previewCommands += "anim_Infobar$TeamStat$In_Out$Team1 0.0 anim_Infobar$TeamStat$In_Out$Team1$In 0.0 ";
								}else if(scorebug.getScorebug_PointBreak().equalsIgnoreCase(KabaddiUtil.AWAY)) {
									previewCommands += "anim_Infobar$TeamStat$In_Out$Team1 0.0 anim_Infobar$TeamStat$In_Out$Team2$In 0.0 ";
								}
							}
							else if(scorebug.getScorebug_freetext() != null && !scorebug.getScorebug_freetext().isEmpty()) {
								previewCommands += "anim_Infobar$FreeText$In_Out 0.0 anim_Infobar$FreeText$In_Out$In 0.0 ";
							}
							else if(scorebug.isScorebug_home_time_out_on_screen() == true){
								previewCommands += "anim_Infobar$DefenderStat$TimeOffCourt$Team1 0.0 anim_Infobar$TimeOffCourt$In_Out$Team1$In 0.0 ";
							}
							else if(scorebug.isScorebug_away_time_out_on_screen() == true){
								previewCommands += "anim_Infobar$DefenderStat$TimeOffCourt$Team2 0.0 anim_Infobar$TimeOffCourt$In_Out$Team2$In 0.0 ";
							}
							
							if(scorebug.getScorebug_Defender().equalsIgnoreCase(KabaddiUtil.HOME)) {
								previewCommands += "anim_Infobar$DefenderStat$In_Out$Team1 0.500 anim_Infobar$DefenderStat$In_Out$Team1$In 0.500";
							}else if(scorebug.getScorebug_Defender().equalsIgnoreCase(KabaddiUtil.AWAY)) {
								previewCommands += "anim_Infobar$DefenderStat$In_Out$Team2 0.500 anim_Infobar$DefenderStat$In_Out$Team2$In 0.500";
							}
							break;
						case "POPULATE-INFOBAR-HOME_TIME_OUT": case "POPULATE-INFOBAR-AWAY_TIME_OUT":
							
							if(scorebug.getScorebug_h2h() != null && !scorebug.getScorebug_h2h().isEmpty()) {
								previewCommands += "anim_Infobar$HeadToHead$In_Out 0.0 anim_Infobar$HeadToHead$In_Out$In 0.0 ";
							}
							else if(scorebug.getScorebug_PointBreak() != null && !scorebug.getScorebug_PointBreak().isEmpty()) {
								if(scorebug.getScorebug_PointBreak().equalsIgnoreCase(KabaddiUtil.HOME)) {
									previewCommands += "anim_Infobar$TeamStat$In_Out$Team1 0.0 anim_Infobar$TeamStat$In_Out$Team1$In 0.0 ";
								}else if(scorebug.getScorebug_PointBreak().equalsIgnoreCase(KabaddiUtil.AWAY)) {
									previewCommands += "anim_Infobar$TeamStat$In_Out$Team1 0.0 anim_Infobar$TeamStat$In_Out$Team2$In 0.0 ";
								}
							}
							else if(scorebug.getScorebug_freetext() != null && !scorebug.getScorebug_freetext().isEmpty()) {
								previewCommands += "anim_Infobar$FreeText$In_Out 0.0 anim_Infobar$FreeText$In_Out$In 0.0 ";
							}
							else if(scorebug.getScorebug_Defender() != null && !scorebug.getScorebug_Defender().isEmpty()) {
								if(scorebug.getScorebug_PointBreak().equalsIgnoreCase(KabaddiUtil.HOME)) {
									previewCommands += "anim_Infobar$DefenderStat$In_Out$Team1 0.0 anim_Infobar$DefenderStat$In_Out$Team1$In 0.0 ";
								}else if(scorebug.getScorebug_PointBreak().equalsIgnoreCase(KabaddiUtil.AWAY)) {
									previewCommands += "anim_Infobar$DefenderStat$In_Out$Team1 0.0 anim_Infobar$DefenderStat$In_Out$Team2$In 0.0 ";
								}
							}
							switch(whichgraphic) {
							case "POPULATE-INFOBAR-HOME_TIME_OUT":
								if(scorebug.isValue_is_swap() == false) {
									if(scorebug.isScorebug_home_time_out_on_screen() == false) {
										previewCommands += "anim_Infobar$TimeOffCourt$In_Out$Team1 0.500 anim_Infobar$TimeOffCourt$In_Out$Team1$In 0.500";
									}
								}else {
									if(scorebug.isScorebug_away_time_out_on_screen() == false) {
										previewCommands += "anim_Infobar$TimeOffCourt$In_Out$Team2 0.500 anim_Infobar$TimeOffCourt$In_Out$Team2$In 0.500";
									}
								}
								break;
							case "POPULATE-INFOBAR-AWAY_TIME_OUT":
								if(scorebug.isValue_is_swap() == false) {
									if(scorebug.isScorebug_away_time_out_on_screen() == false) {
										previewCommands += "anim_Infobar$TimeOffCourt$In_Out$Team2 0.500 anim_Infobar$TimeOffCourt$In_Out$Team2$In 0.500";
									}
								}else {
									if(scorebug.isScorebug_home_time_out_on_screen() == false) {
										previewCommands += "anim_Infobar$TimeOffCourt$In_Out$Team1 0.500 anim_Infobar$TimeOffCourt$In_Out$Team1$In 0.500";
									}
								}
								break;
							}
							break;
					}
										
					break;
				}
			}else if(whichside == 2){
				switch (whichgraphic.toUpperCase()) {
				case "POPULATE-INFOBAR-H2H":
					previewCommands += "anim_Infobar$HeadToHeadChange 0.500 ";
					break;
				case "POPULATE-INFOBAR-FREETEXT":
					previewCommands += "anim_Infobar$FreeTextChange 0.800 ";
					break;
				}
			}
			
			print_writer.println("-1 RENDERER PREVIEW SCENE*/Default/Overlays C:/Temp/Preview.png " + previewCommands + "\0");
			
			break;
		}
	}

	public void processL3Preview(String whichgraphic, PrintWriter print_writer, int whichside, Configurations config,Match match)
	{
		String previewCommands = "";
		System.out.println(whichside +" : "+which_graphics_onscreen);
		switch (config.getBroadcaster().toUpperCase()) {
		case KabaddiUtil.GIPKL:
			if(whichside == 1) {
				switch(whichgraphic.toUpperCase()) {
				case "NAMESUPER_DB": case "NAMESUPER_PLAYER_HOME": case "NAMESUPER_PLAYER_AWAY": case "PLAYER_TACKLE_IN_MATCH": 
				case "PLAYER_RAID_IN_MATCH": case "PLAYER_ALL_ROUND_IN_MATCH": case "LT_GRAPHICS": case "THIS_SERIES_STATS_HOME":
				case "STAFF": case "NAMESUPER-CARD": case "THIS_SERIES_SUPER_RAIDS_TACKLES":
					previewCommands = "anim_Lower_Third$Essentials 1.400 anim_Lower_Third$Essentials$In 1.400 anim_Lower_Third$Essentials$Out 1.400";
					break;
				case "LT-MATCHID": case "LT_MATCH_PROMO": case "LT-SCORELINE":
					previewCommands = "anim_LT_Ident 1.400 anim_LT_Ident$Essentials 1.400 anim_LT_Ident$Essentials$In 1.400 anim_LT_Ident$Essentials$Out 1.400";
					break;
				case "LT-LEADERBOARD": case "LT_TODAY_TOP_PERFORMER":
					previewCommands = "anim_LeaderBoard$Essentials 1.400 anim_LeaderBoard$Essentials$In 1.400 anim_LeaderBoard$Essentials$Out 1.400";
					break;
				case "PLAYER_LAST_FIVE_RAID_IN_MATCH":
					previewCommands = "anim_Last_5_Raids 1.400 anim_Last_5_Raids$Essentials 1.400 anim_Last_5_Raids$Essentials$In 1.400 anim_Last_5_Raids$Essentials$Out 1.400";
					break;
				case "POPULATE-L3-SUPER_POINT":
					previewCommands = "anim_SuperPoints$Essentials 1.400 anim_SuperPoints$Essentials$In 1.400 anim_SuperPoints$Essentials$Out 1.400";
					break;
				case "MINI_POINTS_TABLE": case "MINI_AS_STANDING":
					previewCommands = "Anim_Mini 2.020 Anim_Mini$InOut 1.220 Anim_Mini$InOut$Standings 1.220 Anim_Mini$InOut$Standings$In 1.220 "
							+ "Anim_Mini$InOut$Essentials 1.220 Anim_Mini$InOut$Essentials$In 1.220";
					break;
				}
			}else if(whichside == 2){
				switch (whichgraphic.toUpperCase()) {
				case "NAMESUPER_DB": case "NAMESUPER_PLAYER_HOME": case "NAMESUPER_PLAYER_AWAY": case "PLAYER_TACKLE_IN_MATCH": 
				case "PLAYER_RAID_IN_MATCH": case "PLAYER_ALL_ROUND_IN_MATCH": case "LT_GRAPHICS": case "THIS_SERIES_STATS_HOME":
				case "STAFF": case "NAMESUPER-CARD": case "THIS_SERIES_SUPER_RAIDS_TACKLES":
					previewCommands =  "Anim_LtChange 0.700 Anim_LtChange$Image 0.700 Anim_LtChange$Badge 0.700 Anim_LtChange$Header 0.700 Anim_LtChange$Info 0.700 Anim_LtChange$Sublines 1.200 "
							+ "Anim_LtChange$Lt_Position 0.700";
					break;
				case "LT-MATCHID": case "LT_MATCH_PROMO": case "LT-SCORELINE":
					previewCommands = "anim_LT_IdentChange 0.700";
					break;
				case "LT-LEADERBOARD": case "LT_TODAY_TOP_PERFORMER":
					previewCommands = "Anim_LeaderBoardChange 1.200";
					break;	
				case "LT-PLAYER_LAST_FIVE_RAID_IN_MATCH":
					previewCommands = "Anim_Last_5_RaidsChange 0.700";
					break;
				}
			}
			
			print_writer.println("-1 RENDERER PREVIEW SCENE*/Default/Overlays C:/Temp/Preview.png " + previewCommands + "\0");
			
			break;
		}
	}
	public void processFFPreview(String whichgraphic, PrintWriter print_writer, int whichside, Configurations config,Match match)
	{
		String previewCommands = "";
		switch (config.getBroadcaster().toUpperCase()) {
		case KabaddiUtil.GIPKL:
			if(whichside == 1) {
				switch(whichgraphic.toUpperCase()) {
				case "FF_TACTICAL":
					previewCommands = "anim_Ident 5.360 anim_Ident$In_Out 3.220 anim_Ident$In_Out$Essentials 3.220 anim_Ident$In_Out$Essentials$In 1.500 anim_Ident$In_Out$TeamBadge 3.220 "
							+ "anim_Ident$In_Out$TeamBadge$In 2.320 anim_Ident$In_Out$MatchNumber 3.220 anim_Ident$In_Out$MatchNumber$In 1.500 anim_Ident$In_Out$Footer 3.220 "
							+ "anim_Ident$In_Out$Footer$In 2.400";
					break;
				
				case "FF_MATCHID": case "FF_SCORELINE": case "FF_MATCH_PROMO":
					previewCommands = "anim_Ident 5.360 anim_Ident$In_Out 3.220 anim_Ident$In_Out$Essentials 3.220 anim_Ident$In_Out$Essentials$In 1.500 anim_Ident$In_Out$TeamBadge 3.220 "
							+ "anim_Ident$In_Out$TeamBadge$In 2.320 anim_Ident$In_Out$MatchNumber 3.220 anim_Ident$In_Out$MatchNumber$In 1.500 anim_Ident$In_Out$Footer 3.220 "
							+ "anim_Ident$In_Out$Footer$In 2.400";
					break;
				case "FF_TEAM_LINEUP": case "FF_SQUAD": case "FF_DOUBLE_TEAMS": case "FF_SUBSTITUTES": case "POINTS_TABLE": case "FF_TEAMS": case "FF_MATCHSTATS":
				case "FF_HOME_PLAYERPROFILE": case "FF_AWAY_PLAYERPROFILE": case "ORDER_OF_PLAY": case "FF_FULL_PLAYER_SQUAD": case "LEADERBOARD": case "FF_PLAYOFFTREE":
					previewCommands = "anim_FullFrame 3.240 anim_FullFrame$In_Out 2.100 anim_FullFrame$In_Out$Essentials 2.100 anim_FullFrame$In_Out$Essentials$In 1.500 "
							+ "anim_FullFrame$In_Out$Base 2.100 anim_FullFrame$In_Out$Base$In 1.220 anim_FullFrame$In_Out$Header 2.100 anim_FullFrame$In_Out$Header$In 1.200 "
							+ "anim_FullFrame$In_Out$SubHeader 2.100 anim_FullFrame$In_Out$SubHeader$In 1.990 ";
					switch (whichgraphic.toUpperCase()) {
					case "FF_PLAYOFFTREE":
						previewCommands = previewCommands + "anim_FullFrame$In_Out$PlayOffTree 2.100 anim_FullFrame$In_Out$PlayOffTree$In 1.690";
						break;
					case "FF_TEAM_LINEUP":
						previewCommands = previewCommands + "anim_FullFrame$In_Out$Team 2.100 anim_FullFrame$In_Out$Team$In 1.882";
						break;
					case "FF_SQUAD": case "FF_DOUBLE_TEAMS": case "FF_SUBSTITUTES":
						previewCommands = previewCommands + "anim_FullFrame$In_Out$BothTeams 2.100 anim_FullFrame$In_Out$BothTeams$In 1.882";
						break;
					case "POINTS_TABLE":
						previewCommands = previewCommands + "anim_FullFrame$In_Out$Standings 2.100 anim_FullFrame$In_Out$Standings$In 2.090";
						break;
					case "FF_TEAMS":
						previewCommands = previewCommands + "anim_FullFrame$In_Out$Teams 2.100 anim_FullFrame$In_Out$Teams$In 1.990";
						break;
					case "FF_MATCHSTATS":
						previewCommands = previewCommands + "anim_FullFrame$In_Out$Global_Stats 2.100 anim_FullFrame$In_Out$Global_Stats$In 1.882";
						break;
					case "FF_HOME_PLAYERPROFILE": case "FF_AWAY_PLAYERPROFILE":
						previewCommands = previewCommands + "anim_FullFrame$In_Out$Profile 2.100 anim_FullFrame$In_Out$Profile$In 1.882";
						break;
					case "ORDER_OF_PLAY":
						previewCommands = previewCommands + "anim_FullFrame$In_Out$OrderOfPlay 2.100 anim_FullFrame$In_Out$OrderOfPlay$In 1.882";
						break;
					case "FF_FULL_PLAYER_SQUAD":
						previewCommands = previewCommands + "anim_FullFrame$In_Out$Squad 2.100 anim_FullFrame$In_Out$Squad$In 1.882";
						break;
					case "LEADERBOARD":
						previewCommands = previewCommands + "anim_FullFrame$In_Out$LeaderBoard 2.100 anim_FullFrame$In_Out$LeaderBoard$In 1.710";
						break;
					}
					break;
				
				case "TODAY_TOP_PERFORMER":
					previewCommands = "anim_Fullframes 2.793 anim_Infobar$Push 0.500 anim_Fullframes$In_Out 1.800 anim_Fullframes$In_Out$Essentials 1.800 "
							+ "anim_Fullframes$In_Out$Essentials$In 1.200 ";
					
					switch(whichgraphic.toUpperCase()) {
				case "TODAY_TOP_PERFORMER":
						previewCommands = previewCommands + "anim_Fullframes$In_Out$Header 1.800 anim_Fullframes$In_Out$Header$In 1.200 "
								+ "anim_Fullframes$In_Out$Main$LeaderBoard 1.800 anim_Fullframes$In_Out$Main$LeaderBoard$In 1.300";
						break;
					}
					break;
				}
			}else if(whichside == 2){
				switch (whichgraphic.toUpperCase()) {
				case "FF_HOME_PLAYERPROFILE": case "FF_AWAY_PLAYERPROFILE": case "FF_TEAM_LINEUP":
					previewCommands = "Change_FullFrame 1.982 Change_FullFrame$Base 1.020 Change_FullFrame$Base$Change_Out 1.000 Change_FullFrame$Base$Change_In 1.020 "
							+ "Change_FullFrame$Header 0.800 Change_FullFrame$SubHeader 1.290 Change_FullFrame$SubHeader$Change_Out 0.580 Change_FullFrame$SubHeader$Change_In 1.290 ";
					
					switch (whichgraphic.toUpperCase()) {
					case "FF_HOME_PLAYERPROFILE": case "FF_AWAY_PLAYERPROFILE":
						previewCommands = previewCommands + "Change_FullFrame$Profile 1.702 Change_FullFrame$Profile$Change_Out 0.640 Change_FullFrame$Profile$Change_In 1.702";
						break;
					case "FF_TEAM_LINEUP":
						previewCommands = previewCommands + "Change_FullFrame$Team 1.882 Change_FullFrame$Team$Change_Out 0.640 Change_FullFrame$Team$Change_In 1.882";
						break;
					}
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
				}
			}
			
			print_writer.println("-1 RENDERER PREVIEW SCENE*/Default/FullFrames C:/Temp/Preview.png " + previewCommands + "\0");
			
			break;
		}
	}
	public void clearAll(PrintWriter print_writer) {
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ShiftForFF SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Lower_Third SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_LtChange SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LT_Ident SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Lt_IdentChange SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Last_5_Raids SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Last_5_RaidsChange SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LeaderBoard SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_LeaderBoardChange SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Substitute SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_SubstituteChange SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_SuperPoints SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*SuperPointAnimation SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*SuperPointsLoop SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Bugs SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Mini SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Loop SHOW 0.0\0");
		
		print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*Loop SHOW 0.0\0");
		print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_Ident SHOW 0.0\0");
		print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*Change_Ident SHOW 0.0\0");
		print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*anim_FullFrame SHOW 0.0\0");
		print_writer.println("-1 RENDERER*BACK_LAYER*STAGE*DIRECTOR*Change_FullFrame SHOW 0.0\0");
		
		print_writer.println("-1 RENDERER*STAGE*DIRECTOR*anim_Tactical SHOW 0.0\0");
		print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Change_Tactical SHOW 0.0\0");
	}

}
