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
import com.kabaddi.model.MatchStats;
import com.kabaddi.model.NameSuper;
import com.kabaddi.model.PlayByRaids;
import com.kabaddi.model.PlayByTeams;
import com.kabaddi.model.Player;
import com.kabaddi.model.PlayerPreMatchData;
import com.kabaddi.model.PlayerStats;
import com.kabaddi.model.Staff;
import com.kabaddi.model.VariousText;
import com.kabaddi.model.Team;

public class KCL extends Scene {

	public String session_selected_broadcaster = KabaddiUtil.KCL;

	public ScoreBug scorebug = new ScoreBug();
	public LowerThird lowerThird;
	public String which_graphics_onscreen = "";
	public String photo_path = "C:\\\\Images\\\\KCL\\\\Photos\\\\";
	private String local_photo_path = "\\\\c\\\\Images\\\\KCL\\\\Photos\\\\";
	public String excel_photo_path = "C:\\\\Images\\\\KCL\\\\KPI\\\\";
	private String local_excel_photo_path = "\\\\c\\\\Images\\\\KCL\\\\KPI\\\\";
	public String logo_path = "IMAGE*/Default/Logos/";
	
	public String mascot_left_path = "IMAGE*/Default/Mascot/Left/";
	public String mascot_right_path = "IMAGE*/Default/Mascot/Right/";
	public String mascot_center_path = "IMAGE*/Default/Mascot/Center/";
	
	public String mascot_infobar_left_path = "IMAGE*/Default/Mascot_Infobar/Left/";
	public String mascot_infobar_right_path = "IMAGE*/Default/Mascot_Infobar/Right/";
	
	public String base_path = "IMAGE*/Default/Essentials/Base/";
	public String text_path = "IMAGE*/Default/Essentials/Text/";
	public String base_path1 = "IMAGE*/Default/Base1/";
	public String base_path2 = "IMAGE*/Default/Base2/";
	public String text_path1 = "IMAGE*/Default/Text1/";
	public String text_path2 = "IMAGE*/Default/Text2/";
	public String CENTRE_512 = "\\CENTRE_512\\\\";
	public String LEFT_1024 = "\\\\LEFT_1024\\\\";
	public String RIGHT_1024 = "\\\\RIGHT_1024\\\\";
	public String RIGHT_2048 = "\\RIGHT_2048\\\\";
	public String STRAIGHT_1024 = "\\\\STRAIGHT_1024\\\\";
	public String SMALL_512 = "\\\\SMALL_512\\\\";
	
	private String status = "";
	public int which_side = 0,Lt_FF_WhichSide = 1,home_row=0,away_row=0;
	public String data = "",containerName = "",value = "",which_gfx = "";
	public boolean doOrDieOnScreen = false, superDirectorOnScreen = false, bigEventonScreen = false;
	public String audioenabled = "FALSE";
	public String apienabled = "FALSE";
	
	LeagueTable leagueTable = null;
	public List<PlayerPreMatchData> pastAndCurrMatchDataList = null;
	public List<Player> Playing_Seven,otherSquad;
	public Team LineUp_Team;
	public Match mtch=new Match();
	public Player raider_data;
	public Team team_data;
	public ObjectMapper objectMapper = new ObjectMapper(); 
	
	public KCL() {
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
	
	@SuppressWarnings("unused")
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
		case "POPULATE-INFOBAR-H2H_TOP": case "POPULATE-RAIDER_STATS_PHOTO":
		
		//FF
		case "POPULATE-FF-MATCHID": case "POPULATE-FF-SCORELINE": case "POPULATE-FF_MATCH_PROMO": case "POPULATE-FF-MATCHSTATS": 
		case "POPULATE-FF-TEAMS": case "POPULATE-FF_HOME_PLAYERPROFILE": case "POPULATE-FF_AWAY_PLAYERPROFILE": 
		case "POPULATE-FF_TEAM_LINEUP": case "POPULATE-LEADERBOARD": case "POPULATE-FF-DOUBLE_TEAMS": case "POPULATE-FF_SQUAD":
		case "POPULATE-FF-POINTS_TABLE": case "POPULATE-FF-SUBSTITUTES": case "POPULATE-FF-TEAMANDSUBSTITUTES": case "POPULATE-TODAY_TOP_PERFORMER": 
		case "POPULATE-PHASE": case "POPULATE-FF_TEAM_SQUAD": case "POPULATE-FF_TEAM_SUB":
			
		//LT
		case "POPULATE-L3-NAMESUPER": case "POPULATE-L3-NAMESUPER_PLAYER_HOME": case "POPULATE-L3-NAMESUPER_PLAYER_AWAY":
		case "POPULATE-L3-PLAYER_TACKLE_IN_MATCH": case "POPULATE-L3-PLAYER_RAID_IN_MATCH": case "POPULATE-L3-PLAYER_ALL_ROUND_IN_MATCH":
		case "POPULATE-LT_GRAPHICS": case "POPULATE-LT-MATCHID": case "POPULATE-LT_MATCH_PROMO": case "POPULATE-L3-NAMESUPER-CARD":
		case "POPULATE-LT-SCORELINE": case "POPULATE-L3-THIS_SERIES_HOME": case "POPULATE-L3-STAFF": case "POPULATE-L3-PLAYER_LAST_FIVE_RAID_IN_MATCH":
		case "POPULATE-L3-SUPER_POINT": case "POPULATE-L3-SUB": case "POPULATE-LT-LEADERBOARD": case "POPULATE-LT_TODAY_TOP_PERFORMER":
		case "POPULATE-L3-THIS_SERIES_SUPER_RAIDS_TACKLES": case "POPULATE-L3-SUB_BUG":
			
		//MINI
		case "POPULATE-MINI-POINTS_TABLE": case "POPULATE-MINI-AS_STANDING": 
			
		//BUG
		case "POPULATE-BUGS_DB": case "POPULATE-TIMEOUT_CLOCK":
			
			switch (whatToProcess.toUpperCase()) {
			case "POPULATE-RAIDER": case "POPULATE-RAIDER_STATS": case "POPULATE-INFOBAR-IDENT_DATA": case "POPULATE-INFOBAR-H2H": case "POPULATE-INFOBAR-PB": case "POPULATE-INFOBAR-FREETEXT": 
			case "POPULATE-HOME_NEXT_REVIVAL": case "POPULATE-AWAY_NEXT_REVIVAL": case "POPULATE-INFOBAR-HOME_TIME_OUT": case "POPULATE-INFOBAR-AWAY_TIME_OUT": case "POPULATE-INFOBAR-HOME_DEFENDER": 
			case "POPULATE-INFOBAR-AWAY_DEFENDER": case "POPULATE-INFOBAR-H2H_TOP": case "POPULATE-RAIDER_STATS_PHOTO":
				break;
			case "POPULATE-INFOBAR-IDENT": case "POPULATE-SCOREBUG":
				if(which_graphics_onscreen == "") {
					//scenes.get(0).scene_load(print_writer, session_selected_broadcaster);
				}
				break;
			case "POPULATE-BUGS_DB": case "POPULATE-L3-SUB_BUG":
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
			case "POPULATE-PHASE": case "POPULATE-FF_TEAM_SQUAD": case "POPULATE-FF_TEAM_SUB":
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
			
				populatePointsTableMini(print_writer, valueToProcess.split(",")[0],valueToProcess.split(",")[1],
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
				new_league_table = KabaddiFunctions.PointsTableAsStanding(main_league_table.getLeagueTeams(), match, KabaddiUtil.KCL); 
				
				populatePointsTableStanding(print_writer, valueToProcess.split(",")[0], old_league_table.getLeagueTeams(), new_league_table, match, 
						session_selected_broadcaster, kabaddiService, Integer.valueOf(valueToProcess.split(",")[1]), Lt_FF_WhichSide);
				
				processL3Preview("MINI_AS_STANDING", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-L3-PLAYER_LAST_FIVE_RAID_IN_MATCH":
				data = valueToProcess;
				
				populateLastFiveRaids(print_writer,Integer.valueOf(valueToProcess.split(",")[1]),valueToProcess.split(",")[2], kabaddiService.getAllPlayer(), match,
						session_selected_broadcaster,kabaddiService,config, Lt_FF_WhichSide);
				
				processL3Preview("PLAYER_LAST_FIVE_RAID_IN_MATCH", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-L3-SUB":
				data = valueToProcess;
				
				populateSub(print_writer, Integer.valueOf(valueToProcess.split(",")[1]), Integer.valueOf(valueToProcess.split(",")[2]), 
						match, session_selected_broadcaster,kabaddiService,Lt_FF_WhichSide,config);
				
				processL3Preview("SUB", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-L3-STAFF":
				data = valueToProcess;
				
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
		        
				populateLT(valueToProcess.substring(valueToProcess.lastIndexOf(",")+1),print_writer,config,Lt_FF_WhichSide);
				
				processL3Preview("LT_GRAPHICS", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-L3-NAMESUPER":
				data = valueToProcess;
				
				for(NameSuper ns : kabaddiService.getNameSupers()) {
					  if(ns.getNamesuperId() == Integer.valueOf(valueToProcess.split(",")[1])) {
							populateNameSuperDB(print_writer, valueToProcess.split(",")[0],ns, match, session_selected_broadcaster,Lt_FF_WhichSide);
					  }
				}
				processL3Preview("NAMESUPER_DB", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-L3-NAMESUPER_PLAYER_HOME": case "POPULATE-L3-NAMESUPER_PLAYER_AWAY":
				data = valueToProcess;
				
				populateNameSuperPlayer(print_writer, valueToProcess.split(",")[0],Integer.valueOf(valueToProcess.split(",")[1]), valueToProcess.split(",")[2], valueToProcess.split(",")[3], 
						kabaddiService.getAllPlayer(), match, session_selected_broadcaster, kabaddiService, config, Lt_FF_WhichSide);
				
				processL3Preview(whatToProcess.split("-")[2],print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-L3-THIS_SERIES_SUPER_RAIDS_TACKLES":
				data = valueToProcess;
				populateThisSeriesStats(print_writer, pastAndCurrMatchData,valueToProcess.split(",")[0],Integer.valueOf(valueToProcess.split(",")[1]), valueToProcess.split(",")[2], 
						valueToProcess.split(",")[3],valueToProcess.split(",")[4], match, session_selected_broadcaster,kabaddiService,config, whatToProcess, Lt_FF_WhichSide);
				
				processL3Preview("THIS_SERIES_SUPER_RAIDS_TACKLES", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-L3-THIS_SERIES_HOME":
				data = valueToProcess;
				populateThisSeriesStats(print_writer, pastAndCurrMatchData,valueToProcess.split(",")[0], Integer.valueOf(valueToProcess.split(",")[1]), valueToProcess.split(",")[2], 
						valueToProcess.split(",")[3],valueToProcess.split(",")[4], match,session_selected_broadcaster,kabaddiService,config, whatToProcess, Lt_FF_WhichSide);
				
				processL3Preview("THIS_SERIES_STATS_HOME", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-L3-SUPER_POINT":
				data = valueToProcess;
				
				populateSuperPoint(print_writer, valueToProcess.split(",")[0], Integer.valueOf(valueToProcess.split(",")[1]), valueToProcess.split(",")[2],
						valueToProcess.split(",")[3], match,session_selected_broadcaster,kabaddiService,config, Lt_FF_WhichSide);
				
				processL3Preview("SUPER_POINT", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-L3-PLAYER_TACKLE_IN_MATCH":
				data = valueToProcess;
				populatePlayerTackle(print_writer, valueToProcess.split(",")[0], Integer.valueOf(valueToProcess.split(",")[1]), valueToProcess.split(",")[2],
						valueToProcess.split(",")[3], kabaddiService.getAllPlayer(), match, session_selected_broadcaster, kabaddiService, config, Lt_FF_WhichSide);
				
				processL3Preview("PLAYER_TACKLE_IN_MATCH", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-L3-PLAYER_RAID_IN_MATCH":
				data = valueToProcess;
				populatePlayerRaid(print_writer, valueToProcess.split(",")[0], Integer.valueOf(valueToProcess.split(",")[1]), valueToProcess.split(",")[2], 
						valueToProcess.split(",")[3], kabaddiService.getAllPlayer(), match, session_selected_broadcaster, kabaddiService, config, Lt_FF_WhichSide);
				
				processL3Preview("PLAYER_RAID_IN_MATCH", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-L3-PLAYER_ALL_ROUND_IN_MATCH":
				data = valueToProcess;

				populatePlayerAllRound(print_writer, valueToProcess.split(",")[0], Integer.valueOf(valueToProcess.split(",")[1]), valueToProcess.split(",")[2],
						valueToProcess.split(",")[3], kabaddiService.getAllPlayer(), match, session_selected_broadcaster,kabaddiService,config, Lt_FF_WhichSide);
				
				processL3Preview("PLAYER_ALL_ROUND_IN_MATCH", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-LT-SCORELINE":
				data = valueToProcess;
				
				populateLtScoreLine(print_writer,valueToProcess.split(",")[0], match, session_selected_broadcaster,kabaddiService.getVariousTexts(),Lt_FF_WhichSide);
				
				processL3Preview("LT-SCORELINE", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-LT-MATCHID":
				data = valueToProcess;
				populateLtMatchId(print_writer,valueToProcess.split(",")[0], match, session_selected_broadcaster, kabaddiService.getVariousTexts(),Lt_FF_WhichSide);
				processL3Preview("LT-MATCHID", print_writer, Lt_FF_WhichSide, config, match);
				break;
			case "POPULATE-LT_MATCH_PROMO":
				data = valueToProcess;
				
				for(Fixture fix : KabaddiFunctions.processAllFixtures(kabaddiService)) {
					if(fix.getMatchnumber() == Integer.valueOf(valueToProcess.split(",")[1])) {
						populateLTMatchPromo(print_writer, valueToProcess.split(",")[0],valueToProcess.split(",")[2], fix, match, session_selected_broadcaster, 
								kabaddiService.getGrounds(), Lt_FF_WhichSide);
					}
				}
				
				processL3Preview("LT_MATCH_PROMO", print_writer, Lt_FF_WhichSide, config, match);
				break;	
			case "POPULATE-RAIDER_STATS": case "POPULATE-RAIDER_STATS_PHOTO":
				if(scorebug.getScorebug_which_team_raid().equalsIgnoreCase(KabaddiUtil.HOME)) {
					switch (whatToProcess.toUpperCase()) {
					case "POPULATE-RAIDER_STATS":
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side1$PlayerStat$Out$PlayerImage$img_Player*TEXTURE*IMAGE SET " 
								+ mascot_infobar_left_path + team_data.getTeamBadge() + " \0");
						break;
					case "POPULATE-RAIDER_STATS_PHOTO":
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side1$PlayerStat$Out$PlayerImage$img_Player*TEXTURE*IMAGE SET " 
								+ photo_path + team_data.getTeamBadge() + SMALL_512 + raider_data.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
						break;
					}
					TimeUnit.MILLISECONDS.sleep(500);
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*DataOutForStat$Team1 START \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*GameStatusOutForStat$Team1 START \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*SpecialStats$Team1$In_Out START \0");
				}else if(scorebug.getScorebug_which_team_raid().equalsIgnoreCase(KabaddiUtil.AWAY)) {
					switch (whatToProcess.toUpperCase()) {
					case "POPULATE-RAIDER_STATS":
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side1$PlayerStat$Out$PlayerImage$img_Player*TEXTURE*IMAGE SET " 
								+ mascot_infobar_left_path + team_data.getTeamBadge() + " \0");
						break;
					case "POPULATE-RAIDER_STATS_PHOTO":
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side1$PlayerStat$Out$PlayerImage$img_Player*TEXTURE*IMAGE SET " 
								+ photo_path + team_data.getTeamBadge() + SMALL_512 + raider_data.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
						break;
					}
					TimeUnit.MILLISECONDS.sleep(500);
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*DataOutForStat$Team2 START \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*GameStatusOutForStat$Team2 START \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*SpecialStats$Team2$In_Out START \0");
				}
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ClockBarHide START \0");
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
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Raider$Team1 CONTINUE REVERSE\0");
					}else if(scorebug.getScorebug_last_which_team_raid().equalsIgnoreCase(KabaddiUtil.AWAY)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Raider$Team2 CONTINUE REVERSE\0");
					}
					TimeUnit.MILLISECONDS.sleep(500);
					
					if(scorebug.getScorebug_which_team_raid().equalsIgnoreCase(KabaddiUtil.HOME)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Raider$Team1 START \0");
					}else if(scorebug.getScorebug_which_team_raid().equalsIgnoreCase(KabaddiUtil.AWAY)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Raider$Team2 START \0");
					}
					scorebug.setScorebug_last_which_team_raid(scorebug.getScorebug_which_team_raid());
				}else {
					if(scorebug.getScorebug_which_team_raid().equalsIgnoreCase(KabaddiUtil.HOME)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Raider$Team1 START \0");
					}else if(scorebug.getScorebug_which_team_raid().equalsIgnoreCase(KabaddiUtil.AWAY)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Raider$Team2 START \0");
					}
					scorebug.setScorebug_last_which_team_raid(scorebug.getScorebug_which_team_raid());
				}
				
				break;
				
			case "POPULATE-INFOBAR-HOME_TIME_OUT":
				if(scorebug.isScorebug_on_screen() == true) {
					if(scorebug.isValue_is_swap() == false) {
						if(scorebug.isScorebug_home_time_out_on_screen() == false) {
							scorebug.setTime_out_player(Integer.valueOf(valueToProcess.split(",")[0]));
							populateScoreBugHomeTimeOut(false, scorebug, print_writer, valueToProcess.split(",")[1], swapMatch, kabaddiService, session_selected_broadcaster);
							
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ClockBarHide START \0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*DataOutForStat$Team1 START\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*GameStatusOutForStat$Team1 START\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*SpecialStats$Team1$In_Out$TimeOffCourt START\0");
							scorebug.setScorebug_home_time_out_on_screen(true);
						}
					}else {
						if(scorebug.isScorebug_home_time_out_on_screen() == false) {
							scorebug.setTime_out_player(Integer.valueOf(valueToProcess.split(",")[0]));
							populateScoreBugAwayTimeOut(false, scorebug, print_writer, valueToProcess.split(",")[1], swapMatch, kabaddiService,session_selected_broadcaster);
							
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ClockBarHide START \0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*DataOutForStat$Team2 START\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*GameStatusOutForStat$Team2 START\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*SpecialStats$Team2$In_Out$TimeOffCourt START\0");
							scorebug.setScorebug_home_time_out_on_screen(true);
						}
					}
				}
				break;
				
			case "POPULATE-INFOBAR-AWAY_TIME_OUT":
				if(scorebug.isScorebug_on_screen() == true) {
					if(scorebug.isValue_is_swap() == false) {
						if(scorebug.isScorebug_away_time_out_on_screen() == false) {
							scorebug.setTime_out_player(Integer.valueOf(valueToProcess.split(",")[0]));
							populateScoreBugAwayTimeOut(false, scorebug, print_writer, valueToProcess.split(",")[1], swapMatch, kabaddiService,session_selected_broadcaster);
							
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ClockBarHide START \0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*DataOutForStat$Team2 START\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*GameStatusOutForStat$Team2 START\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*SpecialStats$Team2$In_Out$TimeOffCourt START\0");
							scorebug.setScorebug_away_time_out_on_screen(true);
						}
					}else {
						if(scorebug.isScorebug_away_time_out_on_screen() == false) {
							scorebug.setTime_out_player(Integer.valueOf(valueToProcess.split(",")[0]));
							populateScoreBugHomeTimeOut(false, scorebug, print_writer, valueToProcess.split(",")[1], swapMatch, kabaddiService,session_selected_broadcaster);
							
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ClockBarHide START \0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*DataOutForStat$Team1 START\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*GameStatusOutForStat$Team1 START\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*SpecialStats$Team1$In_Out$TimeOffCourt START\0");
							scorebug.setScorebug_away_time_out_on_screen(true);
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
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*IdentChange START\0");
					
					TimeUnit.MILLISECONDS.sleep(2000);
					populateScoreBugIdent(false, scorebug, print_writer, 1, match,session_selected_broadcaster);
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*IdentChange SHOW 0.0\0");
					
				}
				break;
			case "POPULATE-INFOBAR-H2H_TOP":
				scorebug.setScorebug_h2h_top(valueToProcess.split(",")[0].toUpperCase());
				populateScoreBugH2HTop(false, scorebug, print_writer, 1, swapMatch,session_selected_broadcaster);
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*TopStatShort$In_Out CONTINUE\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*TopStats$In_Out$TeamStat START\0");
				break;
					
			case "POPULATE-INFOBAR-H2H":
				//ScoreBugWhichTopStats(scorebug, print_writer, "H2H");
				
				if(scorebug.getScorebug_Analytics() != null && !scorebug.getScorebug_Analytics().isEmpty()) {
					scorebug.setScorebug_Analytics("H2H");
					scorebug.setScorebug_h2h(valueToProcess.split(",")[0].toUpperCase());
					populateScoreBugH2H(false, scorebug, print_writer, 2, swapMatch,session_selected_broadcaster);
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$Header START\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$Base START\0");
					
					if(!scorebug.getScorebug_Analytics_Last().equalsIgnoreCase(scorebug.getScorebug_Analytics())) {
						switch (scorebug.getScorebug_Analytics_Last()) {
						case "H2H":
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$HeadToHead START\0");
							break;
						case "PB":
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$TeamStat START\0");
							break;
						case "FREE_TEXT":
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$FreeText START\0");
							break;
						case "DEFENDER":
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$PlayerStat START\0");
							break;
						}
					}
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$HeadToHead START\0");
					
					TimeUnit.MILLISECONDS.sleep(2000);
					populateScoreBugH2H(false, scorebug, print_writer, 1, swapMatch,session_selected_broadcaster);
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$Header SHOW 0.0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$Base SHOW 0.0\0");
					
					if(!scorebug.getScorebug_Analytics_Last().equalsIgnoreCase(scorebug.getScorebug_Analytics())) {
						switch (scorebug.getScorebug_Analytics_Last()) {
						case "H2H":
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$HeadToHead SHOW 0.0\0");
							break;
						case "PB":
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$TeamStat SHOW 0.0\0");
							break;
						case "FREE_TEXT":
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$FreeText SHOW 0.0\0");
							break;
						case "DEFENDER":
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$PlayerStat SHOW 0.0\0");
							break;
						}
					}
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Analytics$In_Out$HeadToHead SHOW 1.500\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$HeadToHead SHOW 0.0\0");
					
				}else {
					scorebug.setScorebug_Analytics("H2H");
					scorebug.setScorebug_h2h(valueToProcess.split(",")[0].toUpperCase());
					populateScoreBugH2H(false, scorebug, print_writer, 1, swapMatch, session_selected_broadcaster);
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*TopStatShort$In_Out CONTINUE\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ShiftForAnalytics START\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Analytics$In_Out$Essentials START\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Analytics$In_Out$Header START\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Analytics$In_Out$Base START\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Analytics$In_Out$HeadToHead START\0");
				}
				
				scorebug.setScorebug_Analytics_Last(scorebug.getScorebug_Analytics());
				break;
				
			case "POPULATE-INFOBAR-HOME_DEFENDER": case "POPULATE-INFOBAR-AWAY_DEFENDER":
				//ScoreBugWhichTopStats(scorebug, print_writer, "DEFENDER");
				
				if(Integer.valueOf(valueToProcess.split(",")[1]) == swapMatch.getHomeTeamId()) {
					scorebug.setScorebug_Defender(KabaddiUtil.HOME);
				}else if(Integer.valueOf(valueToProcess.split(",")[1]) == swapMatch.getAwayTeamId()) {
					scorebug.setScorebug_Defender(KabaddiUtil.AWAY);
				}
				
				if(scorebug.getScorebug_Analytics() != null && !scorebug.getScorebug_Analytics().isEmpty()) {
					scorebug.setScorebug_Analytics("DEFENDER");
					populateScoreBugDefender(false, scorebug, print_writer, Integer.valueOf(valueToProcess.split(",")[0]), 2, swapMatch, 
							kabaddiService, session_selected_broadcaster);
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$Header START\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$Base START\0");
					
					if(!scorebug.getScorebug_Analytics_Last().equalsIgnoreCase(scorebug.getScorebug_Analytics())) {
						switch (scorebug.getScorebug_Analytics_Last()) {
						case "H2H":
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$HeadToHead START\0");
							break;
						case "PB":
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$TeamStat START\0");
							break;
						case "FREE_TEXT":
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$FreeText START\0");
							break;
						case "DEFENDER":
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$PlayerStat START\0");
							break;
						}
					}
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$PlayerStat START\0");
					
					TimeUnit.MILLISECONDS.sleep(2000);
					populateScoreBugDefender(false, scorebug, print_writer, Integer.valueOf(valueToProcess.split(",")[0]), 1, swapMatch, 
							kabaddiService, session_selected_broadcaster);
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$Header SHOW 0.0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$Base SHOW 0.0\0");
					
					if(!scorebug.getScorebug_Analytics_Last().equalsIgnoreCase(scorebug.getScorebug_Analytics())) {
						switch (scorebug.getScorebug_Analytics_Last()) {
						case "H2H":
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$HeadToHead SHOW 0.0\0");
							break;
						case "PB":
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$TeamStat SHOW 0.0\0");
							break;
						case "FREE_TEXT":
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$FreeText SHOW 0.0\0");
							break;
						case "DEFENDER":
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$PlayerStat SHOW 0.0\0");
							break;
						}
					}
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Analytics$In_Out$PlayerStat SHOW 1.500\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$PlayerStat SHOW 0.0\0");
					
				}else {
					scorebug.setScorebug_Analytics("DEFENDER");
					populateScoreBugDefender(false, scorebug, print_writer, Integer.valueOf(valueToProcess.split(",")[0]), 1, swapMatch, 
							kabaddiService, session_selected_broadcaster);
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*TopStatShort$In_Out CONTINUE\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ShiftForAnalytics START\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Analytics$In_Out$Essentials START\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Analytics$In_Out$Header START\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Analytics$In_Out$Base START\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Analytics$In_Out$PlayerStat START\0");
				}
				
				scorebug.setScorebug_Analytics_Last(scorebug.getScorebug_Analytics());
				break;
				
			case "POPULATE-INFOBAR-PB":
				//ScoreBugWhichTopStats(scorebug, print_writer, "PB");
				
				if(Integer.valueOf(valueToProcess.split(",")[0]) == swapMatch.getHomeTeamId()) {
					scorebug.setScorebug_PointBreak(KabaddiUtil.HOME);
				}else if(Integer.valueOf(valueToProcess.split(",")[0]) == swapMatch.getAwayTeamId()) {
					scorebug.setScorebug_PointBreak(KabaddiUtil.AWAY);
				}
				
				if(scorebug.getScorebug_Analytics() != null && !scorebug.getScorebug_Analytics().isEmpty()) {
					scorebug.setScorebug_Analytics("PB");
					scorebug.setScorebug_h2h(valueToProcess.split(",")[0].toUpperCase());
					populateScoreBugPointBreak(false, scorebug, print_writer, 2, swapMatch,session_selected_broadcaster);
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$Header START\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$Base START\0");
					
					if(!scorebug.getScorebug_Analytics_Last().equalsIgnoreCase(scorebug.getScorebug_Analytics())) {
						switch (scorebug.getScorebug_Analytics_Last()) {
						case "H2H":
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$HeadToHead START\0");
							break;
						case "PB":
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$TeamStat START\0");
							break;
						case "FREE_TEXT":
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$FreeText START\0");
							break;
						case "DEFENDER":
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$PlayerStat START\0");
							break;
						}
					}
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$TeamStat START\0");
					
					TimeUnit.MILLISECONDS.sleep(2000);
					populateScoreBugPointBreak(false, scorebug, print_writer, 1, swapMatch,session_selected_broadcaster);
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$Header SHOW 0.0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$Base SHOW 0.0\0");
					
					if(!scorebug.getScorebug_Analytics_Last().equalsIgnoreCase(scorebug.getScorebug_Analytics())) {
						switch (scorebug.getScorebug_Analytics_Last()) {
						case "H2H":
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$HeadToHead SHOW 0.0\0");
							break;
						case "PB":
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$TeamStat SHOW 0.0\0");
							break;
						case "FREE_TEXT":
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$FreeText SHOW 0.0\0");
							break;
						case "DEFENDER":
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$PlayerStat SHOW 0.0\0");
							break;
						}
					}
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Analytics$In_Out$TeamStat SHOW 1.500\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$TeamStat SHOW 0.0\0");
					
				}else {
					scorebug.setScorebug_Analytics("PB");
					scorebug.setScorebug_h2h(valueToProcess.split(",")[0].toUpperCase());
					populateScoreBugPointBreak(false, scorebug, print_writer, 1, swapMatch,session_selected_broadcaster);
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*TopStatShort$In_Out CONTINUE\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ShiftForAnalytics START\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Analytics$In_Out$Essentials START\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Analytics$In_Out$Header START\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Analytics$In_Out$Base START\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Analytics$In_Out$TeamStat START\0");
				}
				
				scorebug.setScorebug_Analytics_Last(scorebug.getScorebug_Analytics());
				break;
			case "POPULATE-INFOBAR-FREETEXT":
				scorebug.setScorebug_freetext(valueToProcess.split(",")[0]);
				populateScoreBugFreeText(false, scorebug, print_writer, 1, kabaddiService.getInfobarStats(), session_selected_broadcaster);
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*TopStatShort$In_Out CONTINUE\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*TopStats$In_Out$FreeText START\0");
				break;
				
			case "POPULATE-INFOBAR-IDENT":
				scorebug.setIdent_section(valueToProcess.split(",")[0].toUpperCase());
				populateScoreBugIdent(false, scorebug, print_writer, 1, match,session_selected_broadcaster);
				break;
			case "POPULATE-SCOREBUG":
				populateScoreBug(false, scorebug, print_writer, valueToProcess.split(",")[0],1, swapMatch, session_selected_broadcaster);
				break;
			case "POPULATE-L3-SUB_BUG":
				populateSubBug(print_writer, Integer.valueOf(valueToProcess.split(",")[1]), Integer.valueOf(valueToProcess.split(",")[2]), 
						valueToProcess.split(",")[3], match, session_selected_broadcaster,kabaddiService,Lt_FF_WhichSide,config);
				
				print_writer.println("-1 RENDERER PREVIEW SCENE*/Default/Overlays C:/Temp/Preview.tga " + "anim_SubstituesBug$In_Out 1.000 "
						+ "anim_SubstituesBug$In_Out$Essentials$In 1.000 anim_SubstituesBug$In_Out$Arrow$In 0.900" + "\0");
				break;
			case "POPULATE-BUGS_DB":
				for(Bugs bug : kabaddiService.getBugs()) {
					if(bug.getBugId() == Integer.valueOf(valueToProcess.split(",")[1])) {
						populateBugsDb(print_writer, valueToProcess.split(",")[0], bug, session_selected_broadcaster);
					}
				}
				print_writer.println("-1 RENDERER PREVIEW SCENE*/Default/Overlays C:/Temp/Preview.tga " + "Push 1.000 Anim_Bugs$In_Out 1.000 "
						+ "Anim_Bugs$In_Out$In 1.00" + "\0");
				break;
			case "POPULATE-TIMEOUT_CLOCK":
				populateTimeOut(print_writer, session_selected_broadcaster);
				print_writer.println("-1 RENDERER PREVIEW SCENE*/Default/Overlays C:/Temp/Preview.tga " + "Push 1.000 anim_TimeOutBug$In_Out$In 0.600\0");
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
				populateFFMatchStats(print_writer,valueToProcess.split(",")[0], match, config,kabaddiService);
				processFFPreview("FF_MATCHSTATS", print_writer, 1, config, match);
				break;
			case "POPULATE-PHASE":
				populateFFPhase(print_writer, match, config);
				processFFPreview("FF_PHASE", print_writer, 1, config, match);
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
				which_gfx = valueToProcess.split(",")[2];
				populateTodayTopPerformer(print_writer,valueToProcess.split(",")[0],valueToProcess.split(",")[1], match, 
						kabaddiService, config);
				processFFPreview("LEADERBOARD", print_writer, 1, config, match);
				break;
			case "POPULATE-LEADERBOARD":
				which_gfx = valueToProcess.split(",")[2];
				populateLeaderBoard(print_writer,pastAndCurrMatchData,valueToProcess.split(",")[0],valueToProcess.split(",")[1],valueToProcess.split(",")[3], match, 
						kabaddiService, config);
				processFFPreview("LEADERBOARD", print_writer, 1, config, match);
				break;
			case "POPULATE-LT-LEADERBOARD":
				data = valueToProcess;
				populateLtLeaderBoard(print_writer, pastAndCurrMatchData, valueToProcess.split(",")[0], valueToProcess.split(",")[1],valueToProcess.split(",")[2], 
						match, kabaddiService, config, Lt_FF_WhichSide);
				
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
						valueToProcess.split(",")[3],valueToProcess.split(",")[4], valueToProcess.split(",")[5], match, config, Lt_FF_WhichSide, kabaddiService);
				
				if(whatToProcess.equalsIgnoreCase("POPULATE-FF_HOME_PLAYERPROFILE")) {
					processFFPreview("FF_HOME_PLAYERPROFILE", print_writer, Lt_FF_WhichSide, config, match);
				}
				else if(whatToProcess.equalsIgnoreCase("POPULATE-FF_AWAY_PLAYERPROFILE")) {
					processFFPreview("FF_AWAY_PLAYERPROFILE", print_writer, Lt_FF_WhichSide, config, match);
				}
				
				break;
			case "POPULATE-FF_TEAM_SUB":
				data = valueToProcess;
				if(which_graphics_onscreen == "FF_TEAM_SUB") {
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
				populateFFTeamSub(print_writer,valueToProcess.split(",")[0], match, config, Lt_FF_WhichSide, kabaddiService);
				
				processFFPreview("FF_TEAM_SUB", print_writer, Lt_FF_WhichSide, config, match);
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
			case "POPULATE-FF_TEAM_SQUAD":
				data = valueToProcess;
				if(which_graphics_onscreen == "FF_TEAM_SQUAD") {
					Lt_FF_WhichSide = 2;
				}else {
					Lt_FF_WhichSide = 1;
				}
				if(match.getHomeTeamId() == Integer.valueOf(valueToProcess.split(",")[1])) {
					Playing_Seven = match.getHomeSquad();
					otherSquad = match.getHomeOtherSquad();
					LineUp_Team = match.getHomeTeam();
				}else if(match.getAwayTeamId() == Integer.valueOf(valueToProcess.split(",")[1])) {
					Playing_Seven = match.getAwaySquad();
					otherSquad = match.getAwayOtherSquad();
					LineUp_Team = match.getAwayTeam();
				}
				populateFFSquadMain(print_writer,valueToProcess.split(",")[0],Integer.valueOf(valueToProcess.split(",")[1]), match, 
						config, Lt_FF_WhichSide, kabaddiService);
				
				processFFPreview("FF_TEAM_SQUAD", print_writer, Lt_FF_WhichSide, config, match);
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
		case "ANIMATE-IN-SUPER_TACKLE_ON_HOME": case "ANIMATE-IN-SUPER_TACKLE_ON_AWAY":
		//FF
		case "ANIMATE-IN-LEADERBOARD": case "ANIMATE-IN-TODAY_TOP_PERFORMER": case "ANIMATE-IN-FF_TEAM_SQUAD": case "ANIMATE-IN-PHASE":
		case "ANIMATE-IN-FF_MATCHID": case "ANIMATE-IN-FF_SCORELINE": case "ANIMATE-IN-FF_MATCH_PROMO": case "ANIMATE-IN-FF_MATCHSTATS": 
		case "ANIMATE-IN-FF_TEAMS": case "ANIMATE-IN-FF_HOME_PLAYERPROFILE": case "ANIMATE-IN-FF_AWAY_PLAYERPROFILE": case "ANIMATE-IN-FF_TEAM_LINEUP":
		case "ANIMATE-IN-FF_DOUBLE_TEAMS": case "ANIMATE-IN-FF_SQUAD": case "ANIMATE-IN-POINTS_TABLE": case "ANIMATE-IN-FF_SUBSTITUTES":
		case "ANIMATE-IN-FF_TEAM_SUB":	
		//LT
		case "ANIMATE-IN-NAMESUPER": case "ANIMATE-IN-NAMESUPER_PLAYER_HOME": case "ANIMATE-IN-NAMESUPER_PLAYER_AWAY":
		case "ANIMATE-IN-PLAYER_TACKLE_IN_MATCH": case "ANIMATE-IN-PLAYER_RAID_IN_MATCH": case "ANIMATE-IN-PLAYER_ALL_ROUND_IN_MATCH":
		case "ANIMATE-LT_GRAPHICS": case "ANIMATE-LT-MATCHID": case "ANIMATE-IN-LT_MATCH_PROMO": case "ANIMATE-IN-NAMESUPER_CARD":
		case "ANIMATE-LT-SCORELINE": case "ANIMATE-IN-THIS_SERIES_STATS_HOME": case "ANIMATE-IN-PLAYER_LAST_FIVE_RAID_IN_MATCH": case"ANIMATE-IN-LT-LEADERBOARD": 
		case "ANIMATE-IN-LT_TODAY_TOP_PERFORMER": case "ANIMATE-LT-STAFF": case "ANIMATE-IN-THIS_SERIES_SUPER_RAIDS_TACKLES":
		case "ANIMATE-IN-SUPER_POINT": case "ANIMATE-IN-SUPER_POINT_DIRECTORE": case "ANIMATE-IN-LT_SUB": case "CHANGE_ON_SUBS": case "ANIMATE-IN-SUB_BUG":
		//BUG
		case "ANIMATE-IN-BUGS_DB": case "ANIMATE-IN-TIMEOUT_CLOCK":
			
		//Mini
		case "ANIMATE-MINI-POINTS_TABLE": case "ANIMATE-MINI-AS_STANDING":
			
		//ScoreBug Push In and Out
		case "INFOBAR-OUT": case "INFOBAR-IN": case "ANIMATE-IN-TEAM_FULLNAME": case "ANIMATE-IN-TEAM_STATUS_ON_OFF":
		case "INFOBAR-LEFT": case "INFOBAR-RIGHT":	
			
		//OUT-CLEAR COMMAND
		case "CLEAR-ALL": case "ANIMATE-OUT-SCOREBUG": case "ANIMATE-OUT": 
		case "ANIMATE-OUT-SELECT_RAIDER": case "ANIMATE-OUT-SCOREBUG_STATS": case "ANIMATE-OUT-CLOCK":
			switch (whatToProcess.toUpperCase()) {
			case "INFOBAR-OUT":
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Push START\0");
				break;
			case "INFOBAR-IN":
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Push CONTINUE REVERSE\0");
				break;
			case "INFOBAR-LEFT":
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Push START\0");
				TimeUnit.MILLISECONDS.sleep(200);
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Shrink START\0");
				break;
			case "INFOBAR-RIGHT":
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Shrink CONTINUE REVERSE\0");
				TimeUnit.MILLISECONDS.sleep(200);
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Push CONTINUE REVERSE\0");
				break;	
			case "ANIMATE-IN-IDENT":
				if(scorebug.isScorebug_on_screen() == true) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Infobar$In_Out$Ident SHOW 1.500\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*IdentToNormal CONTINUE REVERSE\0");
				}else {
					AnimateInGraphics(print_writer, "IDENT");
				}
				which_graphics_onscreen = "IDENT";
				scorebug.setScorebug_ident_on_screen(true);
				scorebug.setScorebug_on_screen(false);
				break;
			case "ANIMATE-IN-SCOREBUG":
				if(scorebug.isScorebug_timer_on_screen() == true) {
					//print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TImer SHOW 0.0\0");
				}else if(scorebug.isScorebug_timer_on_screen() == false) {
					//print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Infobar$TImer SHOW 0.500\0");
				}
				
				if(scorebug.isScorebug_ident_on_screen() == true) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*IdentToNormal START\0");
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
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ClockHide START\0");
					scorebug.setScorebug_timer_on_screen(false);
				}else if(scorebug.isScorebug_timer_on_screen() == false) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ClockHide CONTINUE REVERSE\0");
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
				
			case "ANIMATE-IN-TEAM_STATUS_ON_OFF":
				if(scorebug.isScorebug_team_status_on_screen() == false) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*GameStatusOutForStat CONTINUE REVERSE\0");
					scorebug.setScorebug_team_status_on_screen(true);
				}else if(scorebug.isScorebug_team_status_on_screen() == true) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*GameStatusOutForStat START\0");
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
				
			case "ANIMATE-IN-DO_N_DIE_AWAY": case "ANIMATE-IN-SUPER_RAID_AWAY": case "ANIMATE-IN-SUPER_TACKLE_AWAY": case "ANIMATE-IN-ALL_OUT_AWAY": case "ANIMATE-IN-BONUS_ON_AWAY": case "ANIMATE-IN-SUPER_TACKLE_ON_AWAY":
			case "ANIMATE-IN-DO_N_DIE_HOME": case "ANIMATE-IN-SUPER_RAID_HOME": case "ANIMATE-IN-SUPER_TACKLE_HOME": case "ANIMATE-IN-ALL_OUT_HOME": case "ANIMATE-IN-BONUS_ON_HOME": case "ANIMATE-IN-SUPER_TACKLE_ON_HOME":
				if(scorebug.isScorebug_on_screen() == true) {
					switch (whatToProcess.toUpperCase()) {
					case "ANIMATE-IN-DO_N_DIE_AWAY": case "ANIMATE-IN-DO_N_DIE_HOME":
						if(whatToProcess.toUpperCase().contains("HOME")) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side1$select_Graphics*FUNCTION*Omo*vis_con SET 2\0");
						}else if(whatToProcess.toUpperCase().contains("AWAY")) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side1$select_Graphics*FUNCTION*Omo*vis_con SET 2\0");
						}
						break;
					case "ANIMATE-IN-BONUS_ON_AWAY": case "ANIMATE-IN-BONUS_ON_HOME": case "ANIMATE-IN-SUPER_TACKLE_ON_AWAY": case "ANIMATE-IN-SUPER_TACKLE_ON_HOME":
						if(whatToProcess.toUpperCase().contains("HOME")) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side1$select_Graphics*FUNCTION*Omo*vis_con SET 3\0");
						}else if(whatToProcess.toUpperCase().contains("AWAY")) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side1$select_Graphics*FUNCTION*Omo*vis_con SET 3\0");
						}
						break;
					case "ANIMATE-IN-SUPER_RAID_AWAY": case "ANIMATE-IN-SUPER_RAID_HOME": 
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Sponsor$select_Sponsor*FUNCTION*Omo*vis_con SET 1\0");
						break;
					case "ANIMATE-IN-SUPER_TACKLE_AWAY": case "ANIMATE-IN-ALL_OUT_AWAY": case "ANIMATE-IN-SUPER_TACKLE_HOME": case "ANIMATE-IN-ALL_OUT_HOME":
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Sponsor$select_Sponsor*FUNCTION*Omo*vis_con SET 0\0");
						break;
					}
					
					switch (whatToProcess.toUpperCase()) {
					case "ANIMATE-IN-DO_N_DIE_AWAY":
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side1$DoOrDie$txt_Text*GEOM*TEXT SET " + "DO-OR-DIE" + "\0");
						break;
					case "ANIMATE-IN-BONUS_ON_AWAY":
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side1$TeamWipe$txt_Text*GEOM*TEXT SET " + "BONUS ON" + "\0");
						break;
					case "ANIMATE-IN-SUPER_TACKLE_ON_AWAY":
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side1$TeamWipe$txt_Text*GEOM*TEXT SET " + "SUPER TACKLE ON" + "\0");
						break;
					case "ANIMATE-IN-SUPER_RAID_AWAY": case "ANIMATE-IN-SUPER_TACKLE_AWAY": case "ANIMATE-IN-ALL_OUT_AWAY":
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Base$BaseStart$img_Base2*TEXTURE*IMAGE SET " + base_path2 + swapMatch.getAwayTeam().getTeamBadge() + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Base$BaseOut$img_Base1*TEXTURE*IMAGE SET " + base_path1 + swapMatch.getAwayTeam().getTeamBadge() + "\0");
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Text1$Animation$img_Base2*TEXTURE*IMAGE SET " + base_path2 + swapMatch.getAwayTeam().getTeamBadge() + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Text1$Animation$img_Base1*TEXTURE*IMAGE SET " + base_path1 + swapMatch.getAwayTeam().getTeamBadge() + "\0");
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Text2$img_Text1*TEXTURE*IMAGE SET " + text_path1 + swapMatch.getAwayTeam().getTeamBadge() + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Text2$img_Base2*TEXTURE*IMAGE SET " + base_path2 + swapMatch.getAwayTeam().getTeamBadge() + "\0");
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Mascot$img_Mascot_Left*TEXTURE*IMAGE SET " + mascot_left_path + swapMatch.getAwayTeam().getTeamBadge() + "\0");
						
						switch (whatToProcess.toUpperCase()) {
						case "ANIMATE-IN-SUPER_RAID_AWAY": 
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Text1$txt_Event*GEOM*TEXT SET " + "SUPER RAID SUPER RAID"+ "\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Text2$img_Text1$txt_Event*GEOM*TEXT SET " + "SUPER RAID"+ "\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Text2$img_Base2*GEOM*TEXT SET " + "SUPER RAID"+ "\0");
							break;
						case "ANIMATE-IN-SUPER_TACKLE_AWAY":
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Text1$txt_Event*GEOM*TEXT SET " + "SUPER TACKLE SUPER TACKLE"+ "\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Text2$img_Text1$txt_Event*GEOM*TEXT SET " + "SUPER TACKLE"+ "\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Text2$img_Base2*GEOM*TEXT SET " + "SUPER TACKLE"+ "\0");
							break;
						case "ANIMATE-IN-ALL_OUT_AWAY":
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Text1$txt_Event*GEOM*TEXT SET " + "ALL-OUT ALL-OUT"+ "\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Text2$img_Text1$txt_Event*GEOM*TEXT SET " + "ALL-OUT"+ "\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Text2$img_Base2*GEOM*TEXT SET " + "ALL-OUT"+ "\0");
							break;
						}
						break;
					case "ANIMATE-IN-DO_N_DIE_HOME":
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side1$DoOrDie$txt_Text*GEOM*TEXT SET " + "DO-OR-DIE" + "\0");
						break;
					case "ANIMATE-IN-BONUS_ON_HOME": 
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side1$TeamWipe$txt_Text*GEOM*TEXT SET " + "BONUS ON" + "\0");
						break;
					case "ANIMATE-IN-SUPER_TACKLE_ON_HOME":
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side1$TeamWipe$txt_Text*GEOM*TEXT SET " + "SUPER TACKLE ON" + "\0");
						break;
					case "ANIMATE-IN-SUPER_RAID_HOME": case "ANIMATE-IN-SUPER_TACKLE_HOME": case "ANIMATE-IN-ALL_OUT_HOME": 
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Base$BaseStart$img_Base2*TEXTURE*IMAGE SET " + base_path2 + swapMatch.getHomeTeam().getTeamBadge() + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Base$BaseOut$img_Base1*TEXTURE*IMAGE SET " + base_path1 + swapMatch.getHomeTeam().getTeamBadge() + "\0");
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Text1$Animation$img_Base2*TEXTURE*IMAGE SET " + base_path2 + swapMatch.getHomeTeam().getTeamBadge() + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Text1$Animation$img_Base1*TEXTURE*IMAGE SET " + base_path1 + swapMatch.getHomeTeam().getTeamBadge() + "\0");
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Text2$img_Text1*TEXTURE*IMAGE SET " + text_path1 + swapMatch.getHomeTeam().getTeamBadge() + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Text2$img_Base2*TEXTURE*IMAGE SET " + base_path2 + swapMatch.getHomeTeam().getTeamBadge() + "\0");
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Mascot$img_Mascot_Left*TEXTURE*IMAGE SET " + mascot_left_path + swapMatch.getHomeTeam().getTeamBadge() + "\0");
						
						switch (whatToProcess.toUpperCase()) {
						case "ANIMATE-IN-SUPER_RAID_HOME": 
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Text1$txt_Event*GEOM*TEXT SET " + "SUPER RAID SUPER RAID"+ "\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Text2$img_Text1$txt_Event*GEOM*TEXT SET " + "SUPER RAID"+ "\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Text2$img_Base2*GEOM*TEXT SET " + "SUPER RAID"+ "\0");
							break;
						case "ANIMATE-IN-SUPER_TACKLE_HOME":
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Text1$txt_Event*GEOM*TEXT SET " + "SUPER TACKLE SUPER TACKLE"+ "\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Text2$img_Text1$txt_Event*GEOM*TEXT SET " + "SUPER TACKLE"+ "\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Text2$img_Base2*GEOM*TEXT SET " + "SUPER TACKLE"+ "\0");
							break;
						case "ANIMATE-IN-ALL_OUT_HOME":
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Text1$txt_Event*GEOM*TEXT SET " + "ALL-OUT ALL-OUT"+ "\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Text2$img_Text1$txt_Event*GEOM*TEXT SET " + "ALL-OUT"+ "\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$DisruptiveAnimations$Text2$img_Base2*GEOM*TEXT SET " + "ALL-OUT"+ "\0");
							break;
						}
						break;
					}
					
					switch (whatToProcess.toUpperCase()) {
					case "ANIMATE-IN-DO_N_DIE_AWAY": case "ANIMATE-IN-BONUS_ON_AWAY": case "ANIMATE-IN-SUPER_TACKLE_ON_AWAY":
						if(doOrDieOnScreen) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*SpecialStats$Team2$In_Out CONTINUE \0");
							
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ClockBarHide CONTINUE REVERSE \0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*DataOutForStat$Team2 CONTINUE REVERSE \0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*GameStatusOutForStat$Team2 CONTINUE REVERSE \0");
							doOrDieOnScreen = false;
						}else {
							
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ClockBarHide START \0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*DataOutForStat$Team2 START\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*GameStatusOutForStat$Team2 START\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*SpecialStats$Team2$In_Out START \0");
							doOrDieOnScreen = true;
						}
						break;
					case "ANIMATE-IN-SUPER_RAID_AWAY": case "ANIMATE-IN-SUPER_TACKLE_AWAY": case "ANIMATE-IN-ALL_OUT_AWAY": 
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*DisruptiveAnimation START\0");
						break;
					case "ANIMATE-IN-SUPER_RAID_HOME": case "ANIMATE-IN-SUPER_TACKLE_HOME": case "ANIMATE-IN-ALL_OUT_HOME": 
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*DisruptiveAnimation START\0");
						break;
					case "ANIMATE-IN-DO_N_DIE_HOME": case "ANIMATE-IN-BONUS_ON_HOME": case "ANIMATE-IN-SUPER_TACKLE_ON_HOME":
						if(doOrDieOnScreen) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*SpecialStats$Team1$In_Out CONTINUE \0");
							
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ClockBarHide CONTINUE REVERSE \0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*DataOutForStat$Team1 CONTINUE REVERSE \0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*GameStatusOutForStat$Team1 CONTINUE REVERSE \0");
							doOrDieOnScreen = false;
						}else {
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ClockBarHide START \0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*DataOutForStat$Team1 START\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*GameStatusOutForStat$Team1 START\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*SpecialStats$Team1$In_Out START \0");
							doOrDieOnScreen = true;
						}
						break;
					}
				}
				break;
				
			case "ANIMATE-IN-LEADERBOARD": case "ANIMATE-IN-TODAY_TOP_PERFORMER": case "ANIMATE-IN-BUGS_DB": case "ANIMATE-IN-FF_TEAM_SQUAD":
			case "ANIMATE-IN-FF_MATCHID": case "ANIMATE-IN-FF_SCORELINE": case "ANIMATE-IN-FF_MATCH_PROMO": case "ANIMATE-IN-FF_MATCHSTATS": 
			case "ANIMATE-IN-FF_TEAMS": case "ANIMATE-IN-FF_HOME_PLAYERPROFILE": case "ANIMATE-IN-FF_AWAY_PLAYERPROFILE": case "ANIMATE-IN-FF_TEAM_LINEUP":
			case "ANIMATE-IN-FF_DOUBLE_TEAMS": case "ANIMATE-IN-FF_SQUAD": case "ANIMATE-IN-POINTS_TABLE": case "ANIMATE-IN-FF_SUBSTITUTES":
			case "ANIMATE-IN-PHASE": case "ANIMATE-IN-FF_TEAM_SUB": case "ANIMATE-IN-TIMEOUT_CLOCK":
				if(scorebug.isScorebug_on_screen() == true && which_graphics_onscreen == "SCOREBUG") {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*TopStatShort$In_Out CONTINUE\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Push START\0");
				}
				
				if(audioenabled == "TRUE") {
					print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Audio START\0");
				}
				
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Switch START\0");
				
				switch(whatToProcess.toUpperCase()) {
				case "ANIMATE-IN-TIMEOUT_CLOCK":
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_TimeOutBug$In_Out START\0");
					which_graphics_onscreen = "TIMEOUT_CLOCK";
					TimeUnit.MILLISECONDS.sleep(1000);
					print_writer.println("-1 CLOCK3 START\0");
					break;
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
				case "ANIMATE-IN-FF_TEAM_SQUAD":
					if(which_graphics_onscreen == "FF_TEAM_SQUAD") {
						populateAnimation(print_writer, match, session_selected_broadcaster, which_graphics_onscreen, "FF_TEAM_SQUAD",
								kabaddiService,config,pastAndCurrMatchData);
					}else {
						AnimateInGraphics(print_writer, "FF_TEAM_SQUAD");
					}
					which_graphics_onscreen = "FF_TEAM_SQUAD";
					break;
				case "ANIMATE-IN-PHASE":
					if(which_graphics_onscreen == "FF_PHASE") {
						populateAnimation(print_writer, match, session_selected_broadcaster, which_graphics_onscreen, "FF_PHASE",
								kabaddiService,config,pastAndCurrMatchData);
					}else {
						AnimateInGraphics(print_writer, "FF_PHASE");
					}
					which_graphics_onscreen = "FF_PHASE";
					break;
				case "ANIMATE-IN-FF_SUBSTITUTES":
					AnimateInGraphics(print_writer, "FF_SUBSTITUTES");
					which_graphics_onscreen = "FF_SUBSTITUTES";
					break;
				case "ANIMATE-IN-FF_TEAM_SUB":
					if(which_graphics_onscreen == "FF_TEAM_SUB") {
						populateAnimation(print_writer, match, session_selected_broadcaster, which_graphics_onscreen, "FF_TEAM_SUB",
								kabaddiService,config,pastAndCurrMatchData);
					}else {
						AnimateInGraphics(print_writer, "FF_TEAM_SUB");
					}
					which_graphics_onscreen = "FF_TEAM_SUB";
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
			case "ANIMATE-IN-SUB_BUG":
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_SubstituesBug$In_Out START\0");
				which_graphics_onscreen = "SUB_BUG";
				break;
				
			case "ANIMATE-IN-PLAYER_LAST_FIVE_RAID_IN_MATCH": case "ANIMATE-LT-STAFF": case "ANIMATE-LT-SCORELINE": case "ANIMATE-IN-NAMESUPER":
			case "ANIMATE-IN-LT_TODAY_TOP_PERFORMER": case"ANIMATE-IN-LT-LEADERBOARD": case "ANIMATE-IN-THIS_SERIES_SUPER_RAIDS_TACKLES":
			case "ANIMATE-IN-THIS_SERIES_STATS_HOME": case "ANIMATE-IN-SUPER_POINT": case "ANIMATE-IN-NAMESUPER_PLAYER_HOME":
			case "ANIMATE-IN-NAMESUPER_PLAYER_AWAY": case "ANIMATE-IN-PLAYER_TACKLE_IN_MATCH": case "ANIMATE-IN-PLAYER_RAID_IN_MATCH":
			case "ANIMATE-IN-PLAYER_ALL_ROUND_IN_MATCH": case "ANIMATE-LT_GRAPHICS": case "ANIMATE-LT-MATCHID": case "ANIMATE-IN-LT_MATCH_PROMO":
			case "ANIMATE-IN-NAMESUPER_CARD": case "ANIMATE-IN-LT_SUB":
				
				if(scorebug.isScorebug_on_screen() == true && which_graphics_onscreen == "SCOREBUG") {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*TopStatShort$In_Out CONTINUE\0");
					switch(whatToProcess.toUpperCase()) {
					case "ANIMATE-LT-SCORELINE": case "ANIMATE-LT-MATCHID": case "ANIMATE-IN-LT_MATCH_PROMO":
					case "ANIMATE-IN-LT_TODAY_TOP_PERFORMER": case"ANIMATE-IN-LT-LEADERBOARD":	
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Push START\0");
						break;
					default:
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ShiftForAnalytics START\0");
						break;
					}
				}
				
				if(audioenabled == "TRUE") {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Audio START\0");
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
				switch (which_graphics_onscreen) {
				case "SUB_BUG":
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_SubstituesBug START\0");
					which_graphics_onscreen = "SUB_BUG";
					break;
				case "LT_SUB":
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Substitues START\0");
					which_graphics_onscreen = "LT_SUB";
					break;
				}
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
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*SpecialStats$Team1$In_Out CONTINUE \0");
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ClockBarHide CONTINUE REVERSE \0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*DataOutForStat$Team1 CONTINUE REVERSE \0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*GameStatusOutForStat$Team1 CONTINUE REVERSE \0");
					}
					else if(scorebug.getScorebug_which_team_raid().equalsIgnoreCase(KabaddiUtil.AWAY)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*SpecialStats$Team2$In_Out CONTINUE \0");
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ClockBarHide CONTINUE REVERSE \0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*DataOutForStat$Team2 CONTINUE REVERSE \0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*GameStatusOutForStat$Team2 CONTINUE REVERSE \0");
					}
					scorebug.setRaider_stat_on_screen(false);
					raider_data = null;
					team_data = null;
				}
				if(scorebug.getScorebug_last_which_team_raid() != null && !scorebug.getScorebug_last_which_team_raid().isEmpty()) {
					if(scorebug.getScorebug_last_which_team_raid().equalsIgnoreCase(KabaddiUtil.HOME)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Raider$Team1 CONTINUE REVERSE\0");
					}else if(scorebug.getScorebug_last_which_team_raid().equalsIgnoreCase(KabaddiUtil.AWAY)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Raider$Team2 CONTINUE REVERSE\0");
					}
				}
				break;
					
			case "ANIMATE-OUT-SCOREBUG_STATS":
				if(scorebug.getScorebug_Analytics_Last() != null && !scorebug.getScorebug_Analytics_Last().isEmpty()) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Analytics$In_Out$Essentials CONTINUE\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Analytics$In_Out$Header CONTINUE\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Analytics$In_Out$Base CONTINUE\0");
					
					switch (scorebug.getScorebug_Analytics_Last()) {
					case "H2H":
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Analytics$In_Out$HeadToHead CONTINUE\0");
						break;
					case "PB":
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Analytics$In_Out$TeamStat CONTINUE\0");
						break;
					case "FREE_TEXT":
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Analytics$In_Out$FreeText CONTINUE\0");
						break;
					case "DEFENDER":
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics$PlayerStat CONTINUE\0");
						break;
					}
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ShiftForAnalytics CONTINUE REVERSE\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*TopStatShort$In_Out START\0");
					TimeUnit.MILLISECONDS.sleep(1000);
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Analytics SHOW 0.0\0");
				}
				
				if(scorebug.getScorebug_last_h2h_top() != null && !scorebug.getScorebug_last_h2h_top().isEmpty()) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*TopStats$In_Out$TeamStat CONTINUE\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*TopStatShort$In_Out START\0");
					TimeUnit.MILLISECONDS.sleep(1000);
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*TopStats SHOW 0.0\0");
				}
				
				if(scorebug.getScorebug_last_freetext() != null && !scorebug.getScorebug_last_freetext().isEmpty()) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*TopStats$In_Out$FreeText CONTINUE\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*TopStatShort$In_Out START\0");
					TimeUnit.MILLISECONDS.sleep(1000);
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*TopStats SHOW 0.0\0");
				}
				
				if(scorebug.isScorebug_on_screen() == true) {
					if(scorebug.isScorebug_home_time_out_on_screen()) {
						if(scorebug.isValue_is_swap() == false) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*SpecialStats$Team1$In_Out$TimeOffCourt CONTINUE\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ClockBarHide CONTINUE REVERSE \0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*DataOutForStat$Team1 CONTINUE REVERSE\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*GameStatusOutForStat$Team1 CONTINUE REVERSE\0");
						}else {
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*SpecialStats$Team2$In_Out$TimeOffCourt CONTINUE\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ClockBarHide CONTINUE REVERSE \0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*DataOutForStat$Team2 CONTINUE REVERSE\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*GameStatusOutForStat$Team2 CONTINUE REVERSE\0");
						}
						scorebug.setScorebug_home_time_out_on_screen(false);
						TimeUnit.MILLISECONDS.sleep(1000);
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*SpecialStats SHOW 0.0\0");
					}
					if(scorebug.isScorebug_away_time_out_on_screen()) {
						if(scorebug.isValue_is_swap() == false) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*SpecialStats$Team2$In_Out$TimeOffCourt CONTINUE\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ClockBarHide CONTINUE REVERSE \0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*DataOutForStat$Team2 CONTINUE REVERSE\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*GameStatusOutForStat$Team2 CONTINUE REVERSE\0");
						}else {
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*SpecialStats$Team1$In_Out$TimeOffCourt CONTINUE\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ClockBarHide CONTINUE REVERSE \0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*DataOutForStat$Team1 CONTINUE REVERSE\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*GameStatusOutForStat$Team1 CONTINUE REVERSE\0");
						}
						scorebug.setScorebug_away_time_out_on_screen(false);
						TimeUnit.MILLISECONDS.sleep(1000);
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*SpecialStats SHOW 0.0\0");
					}
				}
				
				if(scorebug.isRaider_stat_on_screen() == true) {
					if(scorebug.getScorebug_which_team_raid().equalsIgnoreCase(KabaddiUtil.HOME)) {
			 			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*SpecialStats$Team1$In_Out CONTINUE \0");
						
			 			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ClockBarHide CONTINUE REVERSE \0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*DataOutForStat$Team1 CONTINUE REVERSE \0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*GameStatusOutForStat$Team1 CONTINUE REVERSE \0");
					}
					else if(scorebug.getScorebug_which_team_raid().equalsIgnoreCase(KabaddiUtil.AWAY)) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*SpecialStats$Team2$In_Out CONTINUE \0");
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ClockBarHide CONTINUE REVERSE \0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*DataOutForStat$Team2 CONTINUE REVERSE \0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*GameStatusOutForStat$Team2 CONTINUE REVERSE \0");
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
				scorebug.setScorebug_Analytics("");
				scorebug.setScorebug_Analytics_Last("");
				scorebug.setScorebug_h2h_top("");
				scorebug.setScorebug_last_h2h_top("");
				break;
			case "ANIMATE-OUT":
				switch (which_graphics_onscreen) {
				case "LEADERBOARD": case "TODAY_TOP_PERFORMER":
				case "FF_MATCHID": case "FF_SCORELINE": case "FF_MATCH_PROMO": case "FF_MATCHSTATS": case "FF_TEAMS": case "FF_HOME_PLAYERPROFILE":
				case "FF_AWAY_PLAYERPROFILE": case "FF_TEAM_LINEUP": case "FF_DOUBLE_TEAMS": case "FF_SQUAD": case "POINTS_TABLE": case "FF_SUBSTITUTES":
				case "BUGS_DB": case "FF_TEAM_SQUAD": case "FF_PHASE": case "FF_TEAM_SUB":
					AnimateOutGraphics(print_writer, which_graphics_onscreen);
					if(scorebug.isScorebug_on_screen() == true && which_graphics_onscreen != "SCOREBUG") {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Push CONTINUE REVERSE\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*TopStatShort$In_Out START\0");
						which_graphics_onscreen = "SCOREBUG";
					}else {
						which_graphics_onscreen = "";
					}
					break;
				case "TIMEOUT_CLOCK":
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_TimeOutBug$In_Out CONTINUE\0");
					if(scorebug.isScorebug_on_screen() == true && which_graphics_onscreen != "SCOREBUG") {
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Push CONTINUE REVERSE\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*TopStatShort$In_Out START\0");
						which_graphics_onscreen = "SCOREBUG";
					}else {
						which_graphics_onscreen = "";
					}
					TimeUnit.MILLISECONDS.sleep(500);
					print_writer.println("-1 CLOCK3 STOP\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_TimeOutBug SHOW 0.0\0");
					break;
					
				case "MINI_POINTS_TABLE": case "MINI_AS_STANDING":
					AnimateOutGraphics(print_writer, which_graphics_onscreen);
					if(scorebug.isScorebug_on_screen() == true) {
						which_graphics_onscreen = "SCOREBUG";
					}else {
						which_graphics_onscreen = "";
					}
					break;
				
				case "SUB_BUG":
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_SubstituesBug$In_Out$Essentials CONTINUE\0");
					if(scorebug.isScorebug_on_screen() == true) {
						which_graphics_onscreen = "SCOREBUG";
					}else {
						which_graphics_onscreen = "";
					}
					TimeUnit.MILLISECONDS.sleep(500);
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_SubstituesBug SHOW 0.0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_SubstituesBug SHOW 0.0\0");
					break;
					
				case "NAMESUPER_DB": case "STAFF": case "THIS_SERIES_STATS_HOME": case "NAMESUPER_PLAYER_HOME": case "NAMESUPER_PLAYER_AWAY":
				case "PLAYER_TACKLE_IN_MATCH": case "PLAYER_RAID_IN_MATCH": case "PLAYER_ALL_ROUND_IN_MATCH": case "LT_GRAPHICS":
				case "LT_MATCH_PROMO": case "LT-MATCHID": case "NAMESUPER_CARD": case "LT-SCORELINE": case "PLAYER_LAST_FIVE_RAID_IN_MATCH": 
				case "LT-LEADERBOARD": case "SUPER_POINT": case "LT_TODAY_TOP_PERFORMER": case "THIS_SERIES_SUPER_RAIDS_TACKLES": case "LT_SUB":
					AnimateOutGraphics(print_writer, which_graphics_onscreen);
					if(scorebug.isScorebug_on_screen() == true) {
						switch(which_graphics_onscreen) {
						case "LT_MATCH_PROMO": case "LT-MATCHID": case "LT-SCORELINE": case "LT_TODAY_TOP_PERFORMER":
						case "LT-LEADERBOARD":	
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Push CONTINUE REVERSE\0");
							break;
						default:
							print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ShiftForAnalytics CONTINUE REVERSE\0");
							break;
						}
						print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*TopStatShort$In_Out START\0");
						which_graphics_onscreen = "SCOREBUG";
					}else {
						which_graphics_onscreen = "";
					}
					
					TimeUnit.MILLISECONDS.sleep(1000);
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Analytics SHOW 0.0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics SHOW 0.0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LowerThird SHOW 0.0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_LowerThird SHOW 0.0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_NameSuper SHOW 0.0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_NameSuper SHOW 0.0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Substitues SHOW 0.0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Substitues SHOW 0.0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LtIdent SHOW 0.0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*LtIdentChange SHOW 0.0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_SuperPoints SHOW 0.0\0");
					break;
				}
				break;
			}
			break;
		}
		return null;
	}

	public void ClearAll(PrintWriter print_writer) throws InterruptedException {
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Infobar SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ClockHide SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*GamePartHide SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*IdentChange SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*IdentToNormal SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*TreeAnimation SHOW 0.0\0");
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*RaiderClockBar SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*RaiderClock SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Raider SHOW 0.0\0");
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Shrink_RaiderClock SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ShrinkRaiderClockBar SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Shrink SHOW 0.0\0");
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*DataOutForStat SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*GameStatusOutForStat SHOW 0.0\0");
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ClockBarHide SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*SpecialStats SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_SpecialStats SHOW 0.0\0");
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*TopStats SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*TopStatShort SHOW 0.0\0");
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ShiftForAnalytics SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Analytics SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Push SHOW 0.0\0");
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*DisruptiveAnimation SHOW 0.0\0");
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LowerThird SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_LowerThird SHOW 0.0\0");
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_SuperPoints SHOW 0.0\0");
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_NameSuper SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_NameSuper SHOW 0.0\0");
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Substitues SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Substitues SHOW 0.0\0");
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LtIdent SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*LtIdentChange SHOW 0.0\0");
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_TimeOffCourt SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_TimeOffCourt SHOW 0.0\0");
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LeaderBoard SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_TimeOutBug SHOW 0.0\0");
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_SubstituesBug SHOW 0.0\0");
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_SubstituesBug SHOW 0.0\0");
		
		print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*AsItStands SHOW 0.0\0");

		print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out SHOW 0.0\0");
		print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Playing7_Single$In_Out SHOW 0.0\0");
		print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Profile_Player_Video$In_Out SHOW 0.0\0");
		
		scorebug.setScorebug_h2h("");
		scorebug.setScorebug_last_h2h("");
		scorebug.setScorebug_freetext("");
		scorebug.setScorebug_last_freetext("");
		scorebug.setScorebug_PointBreak("");
		scorebug.setScorebug_Defender("");
		scorebug.setScorebug_last_Defender("");
		scorebug.setScorebug_Analytics("");
		scorebug.setScorebug_Analytics_Last("");
		which_graphics_onscreen = "";
	}
	
	public void AnimateInGraphics(PrintWriter print_writer, String whichGraphic) throws InterruptedException {

		switch (whichGraphic) {
		case "RESET_OVERLAY":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Infobar SHOW 0.0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ClockHide SHOW 0.0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*GamePartHide SHOW 0.0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*IdentChange SHOW 0.0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*IdentToNormal SHOW 0.0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*TreeAnimation SHOW 0.0\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*RaiderClockBar SHOW 0.0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*RaiderClock SHOW 0.0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Raider SHOW 0.0\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*DataOutForStat SHOW 0.0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*GameStatusOutForStat SHOW 0.0\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ClockBarHide SHOW 0.0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*SpecialStats SHOW 0.0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_SpecialStats SHOW 0.0\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*TopStats SHOW 0.0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*TopStatShort SHOW 0.0\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ShiftForAnalytics SHOW 0.0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Analytics SHOW 0.0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_Analytics SHOW 0.0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Push SHOW 0.0\0");
			break;
		case "IDENT":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Infobar$In_Out$Essentials START\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Infobar$In_Out$Ident START\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Loop START\0");
			break;
		case "SCOREBUG":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Infobar$In_Out$Essentials START\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Infobar$In_Out$Normal START\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*TopStatShort$In_Out START\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Loop START\0");
			break;
		case "BUGS_DB":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Bugs$In_Out START\0");
			break;
		case "MINI_POINTS_TABLE": case "MINI_AS_STANDING":
			if(scorebug.isScorebug_on_screen()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Push START\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Shrink START\0");
				TimeUnit.MILLISECONDS.sleep(500);
			}
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*AsItStands$In_Out START\0");
			break;
		case "FF_HOME_PLAYERPROFILE": case "FF_AWAY_PLAYERPROFILE": case "FF_TEAM_LINEUP":
			if(audioenabled == "TRUE") {
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Audio$In START\0");
			}
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$Essentials START\0");
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$Bottom_Info START\0");

			switch (whichGraphic) {
			case "FF_HOME_PLAYERPROFILE": case "FF_AWAY_PLAYERPROFILE":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$Profile START\0");
				if(data.split(",")[5].equalsIgnoreCase("WITH_VIDEO")) {
					TimeUnit.MILLISECONDS.sleep(500);
					print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Profile_Player_Video$In_Out START\0");
				}else {
					print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$Front START\0");
				}
				break;
			case "FF_TEAM_LINEUP":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$Front START\0");
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Playing7_Single$In_Out START\0");
				break;
			}
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*LOOPS START\0");
			break;
		case "FF_MATCHID": case "FF_SCORELINE": case "FF_MATCH_PROMO": case "FF_MATCHSTATS": case "FF_TEAMS": case "LEADERBOARD":  case "TODAY_TOP_PERFORMER":
		case "FF_DOUBLE_TEAMS": case "FF_SQUAD": case "POINTS_TABLE": case "FF_SUBSTITUTES": case "FF_TEAM_SQUAD": case "FF_PHASE": case "FF_TEAM_SUB":
			if(audioenabled == "TRUE") {
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Audio$In START\0");
			}
			
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$Essentials START\0");
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$Bottom_Info START\0");
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$Front START\0");
//			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out START\0");
			
			switch (whichGraphic) {
			case "FF_TEAM_SUB":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$Subs_Single START\0");
				break;
			case "FF_TEAM_SQUAD":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$Squad START\0");
				break;
			case "FF_PHASE":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$PhaseWise START\0");
				break;
			case "POINTS_TABLE":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$PointsTable START\0");
				break;
			case "FF_DOUBLE_TEAMS": case "FF_SUBSTITUTES": case "FF_SQUAD":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$Playing7 START\0");
				break;
			case "LEADERBOARD": case "TODAY_TOP_PERFORMER":
				if(which_gfx.equalsIgnoreCase("TOP_3")) {
					print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$Top3 START\0");
				}else {
					print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$Top5 START\0");
				}
				break;	
			case "FF_TEAMS":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$Teams START\0");
				break;
			case "FF_MATCHSTATS":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$Summary START\0");
				break;
			case "FF_MATCHID": case "FF_SCORELINE": case "FF_MATCH_PROMO":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$MatchID START\0");
				break;
			}
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*LOOPS START\0");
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
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Substitues$In_Out START\0");
			break;
		case "PLAYER_TACKLE_IN_MATCH": case "PLAYER_RAID_IN_MATCH": case "PLAYER_ALL_ROUND_IN_MATCH": case "THIS_SERIES_STATS_HOME": 
		case "THIS_SERIES_SUPER_RAIDS_TACKLES": case "PLAYER_LAST_FIVE_RAID_IN_MATCH":
			if(audioenabled == "TRUE") {
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Audio$In START\0");
			}
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LowerThird$In_Out$Essentials START\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LowerThird$In_Out$Header START\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LowerThird$In_Out$Base START\0");
			switch (whichGraphic) {
			case "PLAYER_LAST_FIVE_RAID_IN_MATCH":
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LowerThird$In_Out$Last_5Matches START\0");
				break;
			default:
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LowerThird$In_Out$PlayerStat START\0");
				break;
			}
			break;
		
		case "NAMESUPER_DB": case "NAMESUPER_PLAYER_HOME": case "NAMESUPER_PLAYER_AWAY": case "NAMESUPER_CARD":
		case "LT_GRAPHICS":
			if(audioenabled == "TRUE") {
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Audio$In START\0");
			}
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_NameSuper$In_Out$Essentials START\0");
			//print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_NameSuper$In_Out$Header START\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_NameSuper$In_Out$Base START\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_NameSuper$In_Out$NameSuper START\0");
			break;
		case "STAFF":
			if(audioenabled == "TRUE") {
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Audio$In START\0");
			}
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_NameSuper$In_Out$Essentials START\0");
			//print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_NameSuper$In_Out$Header START\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_NameSuper$In_Out$Base START\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_NameSuper$In_Out$NameSuper START\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_NameSuper$In_Out$Logo START\0");
			break;	
		case "LT-MATCHID": case "LT_MATCH_PROMO": case "LT-SCORELINE":
			if(audioenabled == "TRUE") {
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Audio$In START\0");
			}
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LtIdent$In_Out START\0");
			break;	
		 case "SUPER_POINT":
			 if(audioenabled == "TRUE") {
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Audio$In START\0");
				}
			 print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_SuperPoints$In_Out START\0");
			 superDirectorOnScreen = false;
			 break;
		}
	}
	public void AnimateOutGraphics(PrintWriter print_writer, String whichGraphic) throws InterruptedException {
		switch (whichGraphic.toUpperCase()) {
		case "IDENT":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Infobar$In_Out$Essentials CONTINUE\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Infobar$In_Out$Ident CONTINUE\0");
			break;
		case "SCOREBUG":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Infobar$In_Out$Essentials CONTINUE\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Infobar$In_Out$Normal CONTINUE\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*TopStatShort$In_Out CONTINUE\0");
			break;
		case "BUGS_DB":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Bugs$In_Out CONTINUE\0");
			TimeUnit.MILLISECONDS.sleep(500);
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Anim_Bugs SHOW 0.0\0");
			break;
		case "MINI_POINTS_TABLE": case "MINI_AS_STANDING":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*AsItStands$In_Out CONTINUE\0");
			TimeUnit.MILLISECONDS.sleep(500);
			if(scorebug.isScorebug_on_screen()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Push START\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Shrink START\0");
			}
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*AsItStands SHOW 0.0\0");
			break;
		case "FF_HOME_PLAYERPROFILE": case "FF_AWAY_PLAYERPROFILE": case "FF_TEAM_LINEUP":
			
			switch (whichGraphic) {
			case "FF_TEAM_LINEUP":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Playing7_Single$In_Out CONTINUE\0");
				break;
			case "FF_HOME_PLAYERPROFILE": case "FF_AWAY_PLAYERPROFILE":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$Profile CONTINUE\0");
				break;
			}
			
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$Bottom_Info CONTINUE\0");
			switch (whichGraphic) {
			case "FF_HOME_PLAYERPROFILE": case "FF_AWAY_PLAYERPROFILE":
				if(data.split(",")[5].equalsIgnoreCase("WITH_VIDEO")) {
					print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Profile_Player_Video$In_Out CONTINUE\0");
				}else {
					print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$Front CONTINUE\0");
				}
				break;
			case "FF_TEAM_LINEUP":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$Front CONTINUE\0");
				break;
			}
			
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$Essentials CONTINUE\0");
			TimeUnit.MILLISECONDS.sleep(1000);
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out SHOW 0.0\0");
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Playing7_Single$In_Out SHOW 0.0\0");
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Profile_Player_Video$In_Out SHOW 0.0\0");
			break;
			
		case "FF_MATCHID": case "FF_SCORELINE": case "FF_MATCH_PROMO": case "FF_MATCHSTATS": case "FF_TEAM_SQUAD": case "FF_PHASE":
		case "FF_TEAMS": case "LEADERBOARD": case "FF_DOUBLE_TEAMS": case "FF_SQUAD": case "POINTS_TABLE": case "FF_SUBSTITUTES": 
		case "TODAY_TOP_PERFORMER": case "FF_TEAM_SUB":
			
			switch (whichGraphic) {
			case "FF_TEAM_SUB":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$Subs_Single CONTINUE\0");
				break;
			case "FF_TEAM_SQUAD":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$Squad CONTINUE\0");
				break;
			case "FF_PHASE":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$PhaseWise CONTINUE\0");
				break;	
			case "POINTS_TABLE":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$PointsTable CONTINUE\0");
				break;
			case "FF_DOUBLE_TEAMS": 
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$Playing7 CONTINUE\0");
				break;
			 case "FF_SUBSTITUTES": 
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$Playing7 CONTINUE\0");
				break;
			case "FF_SQUAD":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$Playing7 CONTINUE\0");
				break;	
			case "LEADERBOARD": case "TODAY_TOP_PERFORMER":
				if(which_gfx.equalsIgnoreCase("TOP_3")) {
					print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$Top3 CONTINUE\0");
				}else {
					print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$Top5 CONTINUE\0");
				}
				break;	
			case "FF_TEAMS":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$Teams CONTINUE\0");
				break;
			case "FF_MATCHSTATS":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$Summary CONTINUE\0");
				break;
			case "FF_MATCHID": case "FF_SCORELINE": case "FF_MATCH_PROMO":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$MatchID CONTINUE\0");
				break;
			}
			
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$Bottom_Info CONTINUE\0");
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$Front CONTINUE\0");
			
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out$Essentials CONTINUE\0");
			
//			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out CONTINUE\0");
			TimeUnit.MILLISECONDS.sleep(1000);
			print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out SHOW 0.0\0");
			//print_writer.println("-1 RENDERER*STAGE*DIRECTOR*anim_Fullframes$In_Out$Header START\0");
			break;
		case "LT-LEADERBOARD": case "LT_TODAY_TOP_PERFORMER":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LeaderBoard CONTINUE\0");
			TimeUnit.MILLISECONDS.sleep(2000);
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LeaderBoard SHOW 0.0\0");
			break;
		case "LT_SUB":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Substitues$In_Out CONTINUE\0");
			TimeUnit.MILLISECONDS.sleep(2000);
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_Substitues SHOW 0.0\0");
			break;
		case "PLAYER_TACKLE_IN_MATCH": case "PLAYER_RAID_IN_MATCH": case "PLAYER_ALL_ROUND_IN_MATCH": case "THIS_SERIES_STATS_HOME": 
		case "THIS_SERIES_SUPER_RAIDS_TACKLES": case "PLAYER_LAST_FIVE_RAID_IN_MATCH":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LowerThird$In_Out$Essentials CONTINUE\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LowerThird$In_Out$Header CONTINUE\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LowerThird$In_Out$Base CONTINUE\0");
			switch (whichGraphic) {
			case "PLAYER_LAST_FIVE_RAID_IN_MATCH":
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LowerThird$In_Out$Last_5Matches CONTINUE\0");
				break;
			default:
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LowerThird$In_Out$PlayerStat CONTINUE\0");
				break;
			}
			break;
			
		case "NAMESUPER_DB": case "NAMESUPER_PLAYER_HOME": case "NAMESUPER_PLAYER_AWAY": case "LT_GRAPHICS": case "NAMESUPER_CARD":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_NameSuper$In_Out$Essentials CONTINUE\0");
			//print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LowerThird$In_Out$Header CONTINUE\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_NameSuper$In_Out$Base CONTINUE\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_NameSuper$In_Out$NameSuper CONTINUE\0");
			break;
		case "STAFF":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_NameSuper$In_Out$Essentials CONTINUE\0");
			//print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LowerThird$In_Out$Header CONTINUE\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_NameSuper$In_Out$Base CONTINUE\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_NameSuper$In_Out$NameSuper CONTINUE\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_NameSuper$In_Out$Logo CONTINUE\0");
			break;	
		case "LT-MATCHID": case "LT_MATCH_PROMO": case "LT-SCORELINE":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_LtIdent$In_Out CONTINUE\0");
			break;	
		case "SUPER_POINT":
			print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*anim_SuperPoints$In_Out CONTINUE\0");
//			if(superDirectorOnScreen) {
//				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*SuperPointAnimation CONTINUE \0");
//				superDirectorOnScreen = false;
//			}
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
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Ident$Team1$DataGrp$Main_Base_Grp$img_Base1*TEXTURE*IMAGE SET " + base_path1 +
					match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Ident$Team1$DataGrp$Name$img_Text1*TEXTURE*IMAGE SET " + text_path1 +
					match.getHomeTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Ident$Team2$DataGrp$Main_Base_Grp$img_Base1*TEXTURE*IMAGE SET " + base_path1 +
					match.getAwayTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Ident$Team2$DataGrp$Name$img_Text1*TEXTURE*IMAGE SET " + text_path1 +
					match.getAwayTeam().getTeamBadge() + "\0");
			break;
		case "SCOREBUG":
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Shrink$Team1$DataGrp$Main_Base_Grp$img_Base1*TEXTURE*IMAGE SET " + base_path1 +
					match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Shrink$Team1$DataGrp$Name$img_Text1*TEXTURE*IMAGE SET " + text_path1 +
					match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Shrink$Team1$DataGrp$ClockBar$WithoutTopStats$img_Base1*TEXTURE*IMAGE SET " + base_path1 +
					match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Shrink$Team1$DataGrp$ClockBar$WithTopStats$img_Base1*TEXTURE*IMAGE SET " + base_path1 +
					match.getHomeTeam().getTeamBadge() + "\0");
			
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Shrink$Team2$DataGrp$Main_Base_Grp$img_Base1*TEXTURE*IMAGE SET " + base_path1 +
					match.getAwayTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Shrink$Team2$DataGrp$Name$img_Text1*TEXTURE*IMAGE SET " + text_path1 +
					match.getAwayTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Shrink$Team2$DataGrp$ClockBar$WithoutTopStats$img_Base1*TEXTURE*IMAGE SET " + base_path1 +
					match.getAwayTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Shrink$Team2$DataGrp$ClockBar$WithTopStats$img_Base1*TEXTURE*IMAGE SET " + base_path1 +
					match.getAwayTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team1$DataGrp$Main_Base_Grp$img_Base1*TEXTURE*IMAGE SET " + base_path1 +
					match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team1$DataGrp$Name$img_Text1*TEXTURE*IMAGE SET " + text_path1 +
					match.getHomeTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team2$DataGrp$Main_Base_Grp$img_Base1*TEXTURE*IMAGE SET " + base_path1 +
					match.getAwayTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team2$DataGrp$Name$img_Text1*TEXTURE*IMAGE SET " + text_path1 +
					match.getAwayTeam().getTeamBadge() + "\0");
			
			//Clock Bar
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team1$DataGrp$ClockBar$WithoutTopStats$img_Base1*TEXTURE*IMAGE SET " 
					+ base_path1 + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team1$DataGrp$ClockBar$WithTopStats$img_Base1*TEXTURE*IMAGE SET " 
					+ base_path1 + match.getHomeTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team2$DataGrp$ClockBar$WithoutTopStats$img_Base1*TEXTURE*IMAGE SET " 
					+ base_path1 + match.getAwayTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team2$DataGrp$ClockBar$WithTopStats$img_Base1*TEXTURE*IMAGE SET " 
					+ base_path1 + match.getAwayTeam().getTeamBadge() + "\0");
			
			//GameStatus
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team1$BottomGrp$Out_ForStat$GameStatus$Base_Grp$img_Base1*TEXTURE*IMAGE SET " 
					+ base_path1 + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team2$BottomGrp$Out_ForStat$GameStatus$Base_Grp$Img_Base01*TEXTURE*IMAGE SET " 
					+ base_path1 + match.getAwayTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team1$AnalyticsGameStatus$Base_Grp$img_Base1*TEXTURE*IMAGE SET " 
					+ base_path1 + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team2$AnalyticsGameStatus$Base_Grp$img_Base1*TEXTURE*IMAGE SET " 
					+ base_path1 + match.getAwayTeam().getTeamBadge() + "\0");
			
			//RaideName
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team1$BottomGrp$Normal$Out_ForStat$RaideName$Base_Grp$img_Base1*TEXTURE*IMAGE SET " 
					+ base_path1 + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team1$BottomGrp$Normal$Out_ForStat$RaideName$Name$Img_Text01*TEXTURE*IMAGE SET " 
					+ text_path1 + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team2$BottomGrp$Normal$Out_ForStat$RaideName$Base_Grp$img_Base1*TEXTURE*IMAGE SET " 
					+ base_path1 + match.getAwayTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team2$BottomGrp$Normal$Out_ForStat$RaideName$Name$Img_Text01*TEXTURE*IMAGE SET " 
					+ text_path1 + match.getAwayTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team1$BottomGrp$TieBreaker$Out_ForStat$RaideName$Base_Grp$img_Base1*TEXTURE*IMAGE SET " 
					+ base_path1 + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team1$BottomGrp$TieBreaker$Out_ForStat$RaideName$Name$Img_Text01*TEXTURE*IMAGE SET " 
					+ text_path1 + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team2$BottomGrp$TieBreaker$Out_ForStat$RaideName$Base_Grp$img_Base1*TEXTURE*IMAGE SET " 
					+ base_path1 + match.getAwayTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team2$BottomGrp$TieBreaker$Out_ForStat$RaideName$Name$Img_Text01*TEXTURE*IMAGE SET " 
					+ text_path1 + match.getAwayTeam().getTeamBadge() + "\0");
			
			//Top Stats
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TopStats$TeamStats$Team1$Base$img_Base1*TEXTURE*IMAGE SET " + base_path1 
					+ match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TopStats$TeamStats$Team1$img_Text1*TEXTURE*IMAGE SET " + text_path1 
					+ match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TopStats$TeamStats$Team2$Base$img_Base1*TEXTURE*IMAGE SET " + base_path1 
					+ match.getAwayTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TopStats$TeamStats$Team2$img_Text1*TEXTURE*IMAGE SET " + text_path1 
					+ match.getAwayTeam().getTeamBadge() + "\0");
			
			//Player Stats
			for(int i=1;i<=2;i++) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side" + i + "$PlayerStat$Out$MainBaseGrp$img_base1"
						+ "*TEXTURE*IMAGE SET " + base_path1 + match.getHomeTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side" + i + "$PlayerStat$Out$MainBaseGrp$img_base1"
						+ "*TEXTURE*IMAGE SET " + base_path1 + match.getAwayTeam().getTeamBadge() + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side" + i + "$FreeText$Out$MainBaseGrp$img_base1"
						+ "*TEXTURE*IMAGE SET " + base_path1 + match.getHomeTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side" + i + "$FreeText$Out$MainBaseGrp$img_base1"
						+ "*TEXTURE*IMAGE SET " + base_path1 + match.getAwayTeam().getTeamBadge() + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side" + i + "$FreeText$Out$img_Text1"
						+ "*TEXTURE*IMAGE SET " + text_path1 + match.getHomeTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side" + i + "$FreeText$Out$img_Text1"
						+ "*TEXTURE*IMAGE SET " + text_path1 + match.getAwayTeam().getTeamBadge() + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side" + i + "$TeamWipe$Out$MainBaseGrp$img_Base1"
						+ "*TEXTURE*IMAGE SET " + base_path1 + match.getHomeTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side" + i + "$TeamWipe$Out$MainBaseGrp$img_Base1"
						+ "*TEXTURE*IMAGE SET " + base_path1 + match.getAwayTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side" + i + "$TeamWipe$Out$img_Text1"
						+ "*TEXTURE*IMAGE SET " + text_path1 + match.getHomeTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side" + i + "$TeamWipe$Out$img_Text1"
						+ "*TEXTURE*IMAGE SET " + text_path1 + match.getAwayTeam().getTeamBadge() + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side" + i + "$TimeOffCourt$Out$MainBaseGrp$img_base1"
						+ "*TEXTURE*IMAGE SET " + base_path1 + match.getHomeTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side" + i + "$TimeOffCourt$Out$MainBaseGrp$img_base1"
						+ "*TEXTURE*IMAGE SET " + base_path1 + match.getAwayTeam().getTeamBadge() + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side" + i + "$TimeOffCourt$Out$Stats_Grp$2_Stats$1" 
						+ "$Base$img_Base2*TEXTURE*IMAGE SET " + base_path2 + match.getHomeTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side" + i + "$TimeOffCourt$Out$Stats_Grp$2_Stats$1" 
						+ "$Text$img_Text2*TEXTURE*IMAGE SET " + text_path2 + match.getHomeTeam().getTeamBadge() + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side" + i + "$TimeOffCourt$Out$Stats_Grp$2_Stats$1" 
						+ "$Base$img_Base2*TEXTURE*IMAGE SET " + base_path2 + match.getAwayTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side" + i + "$TimeOffCourt$Out$Stats_Grp$2_Stats$1" 
						+ "$Text$img_Text2*TEXTURE*IMAGE SET " + text_path2 + match.getAwayTeam().getTeamBadge() + "\0");
				
				for(int j=1;j<=3;j++) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side" + i + "$PlayerStat$Out$Stats_Grp$3_Stats$" + j 
							+ "$Dehighlight$Base$img_Base2*TEXTURE*IMAGE SET " + base_path2 + match.getHomeTeam().getTeamBadge() + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side" + i + "$PlayerStat$Out$Stats_Grp$3_Stats$" + j 
							+ "$Dehighlight$Text$img_Text2*TEXTURE*IMAGE SET " + text_path2 + match.getHomeTeam().getTeamBadge() + "\0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side" + i + "$PlayerStat$Out$Stats_Grp$3_Stats$" + j 
							+ "$Dehighlight$Base$img_Base2*TEXTURE*IMAGE SET " + base_path2 + match.getAwayTeam().getTeamBadge() + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side" + i + "$PlayerStat$Out$Stats_Grp$3_Stats$" + j 
							+ "$Dehighlight$Text$img_Text2*TEXTURE*IMAGE SET " + text_path2 + match.getAwayTeam().getTeamBadge() + "\0");
				}
			}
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
	        print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$" + team + "$BottomGrp$Normal$Out_ForStat$GameStatus$Players$" + i + "*ALPHA*ALPHA SET " + alphaValue + "\0");
	        print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$" + team + "$BottomGrp$AnalyticsGameStatus$Players$" + i + "*ALPHA*ALPHA SET " + alphaValue + "\0");
	    }
	}
	
	public ScoreBug populateScoreBugIdent(boolean is_this_updating, ScoreBug scorebug, PrintWriter print_writer,int which_side,Match match, 
			String selectedbroadcaster) throws IOException, InterruptedException, SAXException, ParserConfigurationException, FactoryConfigurationError {
		if (match == null) {
			System.out.println("ERROR: ScoreBug -> Match is null");
		} else {
			
			switch(scorebug.getIdent_section()) {
			case "MATCH_VENUE":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Ident$Info$Side" + which_side + "$txt_Info*GEOM*TEXT SET " + 
						"SPORTS UNIVERSITY OF HARYANA" + "\0");
				break;
			case "RESULT":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Ident$Info$Side" + which_side + "$txt_Info*GEOM*TEXT SET " + 
						match.getHomeTeamScore() + " - " + match.getAwayTeamScore() + "\0");
				break;
			}
			
			if(is_this_updating == false) {
				
				BaseAndTextColor(print_writer, "IDENT", match);
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Ident$Team1$DataGrp$Name$txt_TeamName*GEOM*TEXT SET " + 
						match.getHomeTeam().getTeamName1() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Ident$Team2$DataGrp$Name$txt_TeamName*GEOM*TEXT SET " + 
						match.getAwayTeam().getTeamName1() + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Ident$MatchNumber$txt_MatchNumber*GEOM*TEXT SET " + 
						match.getMatchIdent() + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Ident$Team1$Mascot$Img_Mascot*TEXTURE*IMAGE SET " + 
						mascot_infobar_left_path + match.getHomeTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Ident$Team2$Mascot$Img_Mascot*TEXTURE*IMAGE SET " + 
						mascot_infobar_right_path + match.getAwayTeam().getTeamBadge() + "\0");
			}
		}
		return scorebug;
	}
	public ScoreBug populateScoreBug(boolean is_this_updating, ScoreBug scorebug, PrintWriter print_writer,String viz_sence_path,int which_side,Match match, 
			String selectedbroadcaster) throws IOException, InterruptedException, SAXException, ParserConfigurationException, FactoryConfigurationError {
		if (match == null) {
			System.out.println("ERROR: ScoreBug -> Match is null");
		} else {
			
			if(is_this_updating == false) {
				for(int i=1;i<=5;i++) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team1$BottomGrp$TieBreaker$GameStatus$" + i + 
							"$select_Status*FUNCTION*Omo*vis_con SET 0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team1$BottomGrp$TieBreaker$GameStatus$" + i + 
							"$Empty$txt_Number*GEOM*TEXT SET \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team2$BottomGrp$TieBreaker$GameStatus$" + i + 
							"$select_Status*FUNCTION*Omo*vis_con SET 0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team2$BottomGrp$TieBreaker$GameStatus$" + i + 
							"$Empty$txt_Number*GEOM*TEXT SET \0");
				}
			}
			
			if(scorebug.getHome_previous_score() < match.getHomeTeamScore()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*TreeAnimation$Team1 START\0");
				TimeUnit.MILLISECONDS.sleep(200);
			}else if(scorebug.getAway_previous_score() < match.getAwayTeamScore()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*TreeAnimation$Team2 START\0");
				TimeUnit.MILLISECONDS.sleep(200);
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Team1$DataGrp$ScoreGroup$txt_Score*GEOM*TEXT SET " + 
					match.getHomeTeamScore() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Team2$DataGrp$ScoreGroup$txt_Score*GEOM*TEXT SET " + 
					match.getAwayTeamScore() + "\0");
			
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Shrink$Team1$DataGrp$ScoreGroup$txt_Score*GEOM*TEXT SET " + 
					match.getHomeTeamScore() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Shrink$Team2$DataGrp$ScoreGroup$txt_Score*GEOM*TEXT SET " + 
					match.getAwayTeamScore() + "\0");
			
			
			scorebug.setHome_previous_score(match.getHomeTeamScore());
			scorebug.setAway_previous_score(match.getAwayTeamScore());
			
			if(match.getApi_Match() != null) {
				setPlayerAlpha(print_writer, match.getApi_Match().getHomeTeamStats().getNo_of_players_on_court(), "Team1");
				setPlayerAlpha(print_writer, match.getApi_Match().getAwayTeamStats().getNo_of_players_on_court(), "Team2");
			}
			
			switch (match.getClock().getMatchHalves().toUpperCase()) {
			case KabaddiUtil.EXTRA1:
				home_row = 0; away_row = 0;
				for(MatchStats ms : match.getMatchStats()) {
					if(ms.getMatchHalves().equalsIgnoreCase(KabaddiUtil.EXTRA1)) {
						if(ms.getStats_type().equalsIgnoreCase("points_raid")) {
							if(ms.getTeamId() == match.getHomeTeamId()) {
								home_row ++;
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team1$BottomGrp$TieBreaker$GameStatus$" + home_row + 
										"$select_Status*FUNCTION*Omo*vis_con SET 1\0");
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team1$BottomGrp$TieBreaker$GameStatus$" + home_row + 
										"$Empty$txt_Number*GEOM*TEXT SET " + ms.getStatsCount() + "\0");
							}else if(ms.getTeamId() == match.getAwayTeamId()) {
								away_row ++;
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team2$BottomGrp$TieBreaker$GameStatus$" + away_row + 
										"$select_Status*FUNCTION*Omo*vis_con SET 1\0");
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team2$BottomGrp$TieBreaker$GameStatus$" + away_row + 
										"$Empty$txt_Number*GEOM*TEXT SET " + ms.getStatsCount() + "\0");
							}
						}else if(ms.getStats_type().equalsIgnoreCase("points_tackle")) {
							if(ms.getTeamId() == match.getHomeTeamId()) {
								away_row ++;
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team2$BottomGrp$TieBreaker$GameStatus$" + away_row + 
										"$select_Status*FUNCTION*Omo*vis_con SET 1\0");
							}else if(ms.getTeamId() == match.getAwayTeamId()) {
								home_row ++;
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team1$BottomGrp$TieBreaker$GameStatus$" + home_row + 
										"$select_Status*FUNCTION*Omo*vis_con SET 1\0");
							}
						}
					}
				}
				break;
			}
			
			switch (match.getClock().getMatchHalves().toUpperCase()) {
			case KabaddiUtil.EXTRA1: case KabaddiUtil.EXTRA2:
				if(match.getClock().getMatchHalves().equalsIgnoreCase("extra1")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$MatchData$GamePart$txt_GamePart*GEOM*TEXT SET TIE-BREAKER \0");
				}else if(match.getClock().getMatchHalves().equalsIgnoreCase("extra2")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$MatchData$GamePart$txt_GamePart*GEOM*TEXT SET GOLDEN RAID \0");
				}
				break;
			default:
				if(match.getClock().getMatchHalves().equalsIgnoreCase(KabaddiUtil.FIRST)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$MatchData$GamePart$txt_GamePart*GEOM*TEXT SET 1st HALF \0");
				}else if(match.getClock().getMatchHalves().equalsIgnoreCase(KabaddiUtil.SECOND)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$MatchData$GamePart$txt_GamePart*GEOM*TEXT SET 2nd HALF \0");
				}else if(match.getClock().getMatchHalves().equalsIgnoreCase("half") || match.getClock().getMatchHalves().equalsIgnoreCase("full")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$MatchData$GamePart$txt_GamePart*GEOM*TEXT SET "
							+ match.getClock().getMatchHalves().toUpperCase() + " TIME" + "\0");
				}
				break;
			}
			
			if(is_this_updating == false) {

				BaseAndTextColor(print_writer, "SCOREBUG", match);
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*GameStatusOutForStat START\0");
				scorebug.setScorebug_team_status_on_screen(false);
				
				switch (match.getClock().getMatchHalves().toUpperCase()) {
				case KabaddiUtil.EXTRA1: case KabaddiUtil.EXTRA2:
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team1$BottomGrp$select_Status*FUNCTION*Omo*vis_con SET 1\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team2$BottomGrp$select_Status*FUNCTION*Omo*vis_con SET 1\0");
					
					if(match.getClock().getMatchHalves().equalsIgnoreCase("extra1")) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TopStatsShort$TeamStats$Text$txt_Text*GEOM*TEXT SET TIE-BREAKER \0");
					}else if(match.getClock().getMatchHalves().equalsIgnoreCase("extra2")) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TopStatsShort$TeamStats$Text$txt_Text*GEOM*TEXT SET GOLDEN RAID \0");
					}
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*ClockHide START\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*GamePartHide START\0");
					break;
				default:
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team1$BottomGrp$select_Status*FUNCTION*Omo*vis_con SET 0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team2$BottomGrp$select_Status*FUNCTION*Omo*vis_con SET 0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$TopStatsShort$TeamStats$Text$txt_Text*GEOM*TEXT SET " + match.getMatchIdent() + "\0");
					break;
				}
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team1$DataGrp$ClockBar$select_Bar*FUNCTION*Omo*vis_con SET 1\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team2$DataGrp$ClockBar$select_Bar*FUNCTION*Omo*vis_con SET 1\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Team1$DataGrp$Name$txt_TeamName*GEOM*TEXT SET " + 
						match.getHomeTeam().getTeamName1() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Team2$DataGrp$Name$txt_TeamName*GEOM*TEXT SET " + 
						match.getAwayTeam().getTeamName1() + "\0");
				
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Shrink$Team1$DataGrp$Name$txt_TeamName*GEOM*TEXT SET " + 
						match.getHomeTeam().getTeamName1() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Shrink$Team2$DataGrp$Name$txt_TeamName*GEOM*TEXT SET " + 
						match.getAwayTeam().getTeamName1() + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Team1$Mascot$Img_Mascot*TEXTURE*IMAGE SET " + 
						mascot_infobar_left_path + match.getHomeTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$Team2$Mascot$Img_Mascot*TEXTURE*IMAGE SET " + 
						mascot_infobar_right_path + match.getAwayTeam().getTeamBadge() + "\0");
			}
		}
		return scorebug;
	}
	public ScoreBug populateRaider(ScoreBug scorebug, PrintWriter print_writer,String player_id,Match match, KabaddiService kabaddiservice, String selectedbroadcaster) throws IOException, InterruptedException {
		if (match == null) {
			System.out.println("ERROR: ScoreBug -> Match is null");
		} else {
			
			raider_data = kabaddiservice.getAllPlayer().stream().filter(plyrs -> plyrs.getPlayerId() == Integer.valueOf(player_id.split(",")[0])).findAny().orElse(null);
			team_data = kabaddiservice.getTeams().stream().filter(tm -> tm.getTeamId() == raider_data.getTeamId()).findAny().orElse(null);
			
			if(scorebug.getScorebug_which_team_raid().equalsIgnoreCase(KabaddiUtil.HOME)) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team1$Normal$RaideName$Name$txt_Name*GEOM*TEXT SET " + raider_data.getFull_name().toUpperCase() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team1$Normal$RaideName$Raider$txt_Role*GEOM*TEXT SET " + "RAIDER" + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team1$TieBreaker$RaideName$Name$txt_Name*GEOM*TEXT SET " + raider_data.getFull_name().toUpperCase() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team1$TieBreaker$RaideName$Raider$txt_Role*GEOM*TEXT SET " + "RAIDER" + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side1$PlayerStat$Header$HeaderAll$txt_Name*GEOM*TEXT SET " + raider_data.getFull_name().toUpperCase() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side1$PlayerStat$Header$HeaderAll$txt_SubHead*GEOM*TEXT SET " + "RAIDER" + "\0");
				
//				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side1$PlayerStat$Out$PlayerImage$img_Player*TEXTURE*IMAGE SET " 
//						+ logo_path + team_data.getTeamBadge() + " \0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side1$select_Graphics*FUNCTION*Omo*vis_con SET 0\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side1$PlayerStat$Out$Stats_Grp$select_StatNumber"
						+ "*FUNCTION*Omo*vis_con SET 3\0");
				for(int i=1;i<=3;i++) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side1$PlayerStat$Out$Stats_Grp$3_Stats$"+ i
							+ "$select_Highlight*FUNCTION*Omo*vis_con SET 0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side1$PlayerStat$Out$Stats_Grp$3_Stats$"+ i
							+ "$Dehighlight$Text$select_LineNumber*FUNCTION*Omo*vis_con SET 1\0");
				}
				
				//STATS
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side1$PlayerStat$Out$Stats_Grp$3_Stats$1$Dehighlight$2Line$txt_Title"
						+ "*GEOM*TEXT SET " + "RAIDS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side1$PlayerStat$Out$Stats_Grp$3_Stats$2$Dehighlight$2Line$txt_Title"
						+ "*GEOM*TEXT SET " + "RAID POINTS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side1$PlayerStat$Out$Stats_Grp$3_Stats$3$Dehighlight$2Line$txt_Title"
						+ "*GEOM*TEXT SET " + "RAID SR" + "\0");
				
				for(PlayerStats plyrStat : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
					if(plyrStat.getPlayerId() == Integer.valueOf(raider_data.getPlayerAPIId())) {
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side1$PlayerStat$Out$Stats_Grp$3_Stats$1$Dehighlight$2Line$txt_StatValue"
								+ "*GEOM*TEXT SET " + plyrStat.getRaids().get(0).getTotalRaids() + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side1$PlayerStat$Out$Stats_Grp$3_Stats$2$Dehighlight$2Line$txt_StatValue"
								+ "*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
						
						if(plyrStat.getRaids().get(0).getTotalRaids() > 0) {
							double sr_val = (((double)plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() / 
									(double)plyrStat.getRaids().get(0).getTotalRaids()) * 100);
							
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side1$PlayerStat$Out$Stats_Grp$3_Stats$3$Dehighlight$2Line$txt_StatValue"
									+ "*GEOM*TEXT SET " + (sr_val > 0 ? (int)sr_val : "-") + "\0");
						}else {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side1$PlayerStat$Out$Stats_Grp$3_Stats$3$Dehighlight$2Line$txt_StatValue"
									+ "*GEOM*TEXT SET -\0");
						}
					}
				}
				
			}else if(scorebug.getScorebug_which_team_raid().equalsIgnoreCase(KabaddiUtil.AWAY)) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team2$Normal$RaideName$Name$txt_Name*GEOM*TEXT SET " + raider_data.getFull_name().toUpperCase() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team2$Normal$RaideName$Raider$txt_Role*GEOM*TEXT SET " + "RAIDER" + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team2$TieBreaker$RaideName$Name$txt_Name*GEOM*TEXT SET " + raider_data.getFull_name().toUpperCase() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$ShiftForAnalytics$Team2$TieBreaker$RaideName$Raider$txt_Role*GEOM*TEXT SET " + "RAIDER" + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side1$PlayerStat$Header$HeaderAll$txt_Name*GEOM*TEXT SET " + raider_data.getFull_name().toUpperCase() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side1$PlayerStat$Header$HeaderAll$txt_SubHead*GEOM*TEXT SET " + "RAIDER" + "\0");
				
//				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side1$PlayerStat$Out$PlayerImage$img_Player*TEXTURE*IMAGE SET " 
//						+ logo_path + team.getTeamBadge() + " \0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side1$select_Graphics*FUNCTION*Omo*vis_con SET 0\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side1$PlayerStat$Out$Stats_Grp$select_StatNumber"
						+ "*FUNCTION*Omo*vis_con SET 3\0");
				for(int i=1;i<=3;i++) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side1$PlayerStat$Out$Stats_Grp$3_Stats$"+ i
							+ "$select_Highlight*FUNCTION*Omo*vis_con SET 0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side1$PlayerStat$Out$Stats_Grp$3_Stats$"+ i
							+ "$Dehighlight$Text$select_LineNumber*FUNCTION*Omo*vis_con SET 1\0");
				}
				
				//STATS
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side1$PlayerStat$Out$Stats_Grp$3_Stats$1$Dehighlight$2Line$txt_Title"
						+ "*GEOM*TEXT SET " + "RAIDS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side1$PlayerStat$Out$Stats_Grp$3_Stats$2$Dehighlight$2Line$txt_Title"
						+ "*GEOM*TEXT SET " + "RAID POINTS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side1$PlayerStat$Out$Stats_Grp$3_Stats$3$Dehighlight$2Line$txt_Title"
						+ "*GEOM*TEXT SET " + "RAID SR" + "\0");
				
				for(PlayerStats plyrStat : match.getApi_Match().getAwayTeamStats().getPlayerStats()) {
					if(plyrStat.getPlayerId() == Integer.valueOf(raider_data.getPlayerAPIId())) {
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side1$PlayerStat$Out$Stats_Grp$3_Stats$1$Dehighlight$2Line$txt_StatValue"
								+ "*GEOM*TEXT SET " + plyrStat.getRaids().get(0).getTotalRaids() + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side1$PlayerStat$Out$Stats_Grp$3_Stats$2$Dehighlight$2Line$txt_StatValue"
								+ "*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
						
						if(plyrStat.getRaids().get(0).getTotalRaids() > 0) {
							double sr_val = (((double)plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() / 
									(double)plyrStat.getRaids().get(0).getTotalRaids()) * 100);
							
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side1$PlayerStat$Out$Stats_Grp$3_Stats$3$Dehighlight$2Line$txt_StatValue"
									+ "*GEOM*TEXT SET " + (sr_val > 0 ? (int)sr_val : "-") + "\0");
						}else {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side1$PlayerStat$Out$Stats_Grp$3_Stats$3$Dehighlight$2Line$txt_StatValue"
									+ "*GEOM*TEXT SET -\0");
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
			
			if(is_this_updating == false) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Header$Side" + which_side + "$select_SubHeaderStyle"
						+ "*FUNCTION*Omo*vis_con SET 1\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$select_Graphics"
						+ "*FUNCTION*Omo*vis_con SET 1\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$HeadToHead$Data_Grp$Name_Grp$Team1$txt_Name"
						+ "*GEOM*TEXT SET " + match.getHomeTeam().getTeamName1() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$HeadToHead$Data_Grp$Name_Grp$Team2$txt_Name"
						+ "*GEOM*TEXT SET " + match.getAwayTeam().getTeamName1() + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$HeadToHead$PlayerImage$Team1$img_Player"
						+ "*TEXTURE*IMAGE SET " + mascot_infobar_left_path + match.getHomeTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$HeadToHead$PlayerImage$Team2$img_Player"
						+ "*TEXTURE*IMAGE SET " + mascot_infobar_right_path + match.getAwayTeam().getTeamBadge() + "\0");
				
				//MainBase
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$MainBaseGrp$Side" + which_side + "$img_base1*TEXTURE*IMAGE SET " 
						+ base_path1 + "TLogo" + "\0");
			}
			
			switch(scorebug.getScorebug_h2h()) {
			case "FIVE":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$HeadToHead$Data_Grp$Stats_Grp$1$Text$"
						+ "txt_StatValue*GEOM*TEXT SET " + match.getApi_Match().getHomeTeamStats().getPointsNminutes().getFive() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Header$Side" + which_side + "$WithImage$txt_SubHead*GEOM*TEXT SET " 
						+ "POINTS IN LAST 5 MINS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$HeadToHead$Data_Grp$Stats_Grp$2$Text$"
						+ "txt_StatValue*GEOM*TEXT SET " + match.getApi_Match().getAwayTeamStats().getPointsNminutes().getFive() + "\0");
				break;
			case "TEN":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$HeadToHead$Data_Grp$Stats_Grp$1$Text$"
						+ "txt_StatValue*GEOM*TEXT SET " + match.getApi_Match().getHomeTeamStats().getPointsNminutes().getTen() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Header$Side" + which_side + "$WithImage$txt_SubHead*GEOM*TEXT SET " 
						+ "POINTS IN LAST 10 MINS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$HeadToHead$Data_Grp$Stats_Grp$2$Text$"
						+ "txt_StatValue*GEOM*TEXT SET " + match.getApi_Match().getAwayTeamStats().getPointsNminutes().getTen() + "\0");
				break;
			case "ALL_OUT":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$HeadToHead$Data_Grp$Stats_Grp$1$Text$"
						+ "txt_StatValue*GEOM*TEXT SET " + match.getApi_Match().getHomeTeamStats().getPoints().get(0).getAll_out_points() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Header$Side" + which_side + "$WithImage$txt_SubHead*GEOM*TEXT SET " 
						+ "ALL-OUT POINTS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$HeadToHead$Data_Grp$Stats_Grp$2$Text$"
						+ "txt_StatValue*GEOM*TEXT SET " + match.getApi_Match().getAwayTeamStats().getPoints().get(0).getAll_out_points() + "\0");
				break;
			case "BOUNS_POINTS":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$HeadToHead$Data_Grp$Stats_Grp$1$Text$"
						+ "txt_StatValue*GEOM*TEXT SET " + match.getApi_Match().getHomeTeamStats().getPoints().get(0).getRaid_points().get(0).getRaidBounsPoints() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$AllGraphics$Header$Side" + which_side + "$WithImage$txt_SubHead*GEOM*TEXT SET " 
						+ "BOUNS POINTS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$HeadToHead$Data_Grp$Stats_Grp$2$Text$"
						+ "txt_StatValue*GEOM*TEXT SET " + match.getApi_Match().getAwayTeamStats().getPoints().get(0).getRaid_points().get(0).getRaidBounsPoints() + "\0");
				break;
			case "RAID_POINTS":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$HeadToHead$Data_Grp$Stats_Grp$1$Text$"
						+ "txt_StatValue*GEOM*TEXT SET " + match.getApi_Match().getHomeTeamStats().getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Header$Side" + which_side + "$WithImage$txt_SubHead*GEOM*TEXT SET " 
						+ "RAID POINTS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$HeadToHead$Data_Grp$Stats_Grp$2$Text$"
						+ "txt_StatValue*GEOM*TEXT SET " + match.getApi_Match().getAwayTeamStats().getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
				break;
			case "UNSUCCESSFUL_RAIDS":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$HeadToHead$Data_Grp$Stats_Grp$1$Text$"
						+ "txt_StatValue*GEOM*TEXT SET " + match.getApi_Match().getHomeTeamStats().getRaids().get(0).getUnsuccessfulRaids() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Header$Side" + which_side + "$WithImage$txt_SubHead*GEOM*TEXT SET " 
						+ "UNSUCCESSFUL RAIDS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$HeadToHead$Data_Grp$Stats_Grp$2$Text$"
						+ "txt_StatValue*GEOM*TEXT SET " + match.getApi_Match().getAwayTeamStats().getRaids().get(0).getUnsuccessfulRaids() + "\0");
				break;
			case "SUCCESSFUL_RAIDS":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$HeadToHead$Data_Grp$Stats_Grp$1$Text$"
						+ "txt_StatValue*GEOM*TEXT SET " + match.getApi_Match().getHomeTeamStats().getRaids().get(0).getSuccessfulRaids() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Header$Side" + which_side + "$WithImage$txt_SubHead*GEOM*TEXT SET " 
						+ "SUCCESSFUL RAIDS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$HeadToHead$Data_Grp$Stats_Grp$2$Text$"
						+ "txt_StatValue*GEOM*TEXT SET " + match.getApi_Match().getAwayTeamStats().getRaids().get(0).getSuccessfulRaids() + "\0");
				break;
			case "SUPER_RAIDS":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$HeadToHead$Data_Grp$Stats_Grp$1$Text$"
						+ "txt_StatValue*GEOM*TEXT SET " + match.getApi_Match().getHomeTeamStats().getRaids().get(0).getSuperRaids() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Header$Side" + which_side + "$WithImage$txt_SubHead*GEOM*TEXT SET " 
						+ "SUPER RAIDS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$HeadToHead$Data_Grp$Stats_Grp$2$Text$"
						+ "txt_StatValue*GEOM*TEXT SET " + match.getApi_Match().getAwayTeamStats().getRaids().get(0).getSuperRaids() + "\0");
				break;
			case "TACKLE_POINTS":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$HeadToHead$Data_Grp$Stats_Grp$1$Text$"
						+ "txt_StatValue*GEOM*TEXT SET " + match.getApi_Match().getHomeTeamStats().getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Header$Side" + which_side + "$WithImage$txt_SubHead*GEOM*TEXT SET " 
						+ "TACKLE POINTS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$HeadToHead$Data_Grp$Stats_Grp$2$Text$"
						+ "txt_StatValue*GEOM*TEXT SET " + match.getApi_Match().getAwayTeamStats().getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
				break;
			case "UNSUCCESSFUL_TACKLES":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$HeadToHead$Data_Grp$Stats_Grp$1$Text$"
						+ "txt_StatValue*GEOM*TEXT SET " + match.getApi_Match().getHomeTeamStats().getTackles().get(0).getUnsuccessfulTackles() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Header$Side" + which_side + "$WithImage$txt_SubHead*GEOM*TEXT SET " 
						+ "UNSUCCESSFUL TACKLES" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$HeadToHead$Data_Grp$Stats_Grp$2$Text$"
						+ "txt_StatValue*GEOM*TEXT SET " + match.getApi_Match().getAwayTeamStats().getTackles().get(0).getUnsuccessfulTackles() + "\0");
				break;
			case "SUCCESSFUL_TACKLES":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$HeadToHead$Data_Grp$Stats_Grp$1$Text$"
						+ "txt_StatValue*GEOM*TEXT SET " + match.getApi_Match().getHomeTeamStats().getTackles().get(0).getSuccessfulTackles() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Header$Side" + which_side + "$WithImage$txt_SubHead*GEOM*TEXT SET " 
						+ "SUCCESSFUL TACKLES"  + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$HeadToHead$Data_Grp$Stats_Grp$2$Text$"
						+ "txt_StatValue*GEOM*TEXT SET " + match.getApi_Match().getAwayTeamStats().getTackles().get(0).getSuccessfulTackles() + "\0");
				break;
			case "SUPER_TACKLE":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$HeadToHead$Data_Grp$Stats_Grp$1$Text$"
						+ "txt_StatValue*GEOM*TEXT SET " + match.getApi_Match().getHomeTeamStats().getTackles().get(0).getSuperTackles() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Header$Side" + which_side + "$WithImage$txt_SubHead*GEOM*TEXT SET " 
						+ "SUPER TACKLES" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$HeadToHead$Data_Grp$Stats_Grp$2$Text$"
						+ "txt_StatValue*GEOM*TEXT SET " + match.getApi_Match().getAwayTeamStats().getTackles().get(0).getSuperTackles() + "\0");
				break;
			}
			scorebug.setScorebug_last_h2h(scorebug.getScorebug_h2h());
		}
		return scorebug;
	}
	public ScoreBug populateScoreBugH2HTop(boolean is_this_updating, ScoreBug scorebug, PrintWriter print_writer,int which_side, Match match, 
			String selectedbroadcaster) throws IOException, InterruptedException, SAXException, ParserConfigurationException, FactoryConfigurationError {
		if (match == null) {
			System.out.println("ERROR: ScoreBug -> Match is null");
		} else {
			
			switch(scorebug.getScorebug_h2h_top()) {
			case "FIVE":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$Team1$txt_StatValue*GEOM*TEXT SET " 
						+ match.getApi_Match().getHomeTeamStats().getPointsNminutes().getFive() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$HeaderAll$txt_SubHead*GEOM*TEXT SET " 
						+ "POINTS IN LAST 5 MINS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$Team2$txt_StatValue*GEOM*TEXT SET " 
						+ match.getApi_Match().getAwayTeamStats().getPointsNminutes().getFive() + "\0");
				break;
			case "TEN":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$Team1$txt_StatValue*GEOM*TEXT SET " 
						+ match.getApi_Match().getHomeTeamStats().getPointsNminutes().getTen() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$HeaderAll$txt_SubHead*GEOM*TEXT SET " 
						+ "POINTS IN LAST 10 MINS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$Team2$txt_StatValue*GEOM*TEXT SET " 
						+ match.getApi_Match().getAwayTeamStats().getPointsNminutes().getTen() + "\0");
				break;
			case "ALL_OUT":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$Team1$txt_StatValue*GEOM*TEXT SET " 
						+ match.getApi_Match().getHomeTeamStats().getPoints().get(0).getAll_out_points() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$HeaderAll$txt_SubHead*GEOM*TEXT SET " 
						+ "ALL-OUT POINTS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$Team2$txt_StatValue*GEOM*TEXT SET " 
						+ match.getApi_Match().getAwayTeamStats().getPoints().get(0).getAll_out_points() + "\0");
				break;
			case "BOUNS_POINTS":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$Team1$txt_StatValue*GEOM*TEXT SET " 
						+ match.getApi_Match().getHomeTeamStats().getPoints().get(0).getRaid_points().get(0).getRaidBounsPoints() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$HeaderAll$txt_SubHead*GEOM*TEXT SET " 
						+ "BOUNS POINTS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$Team2$txt_StatValue*GEOM*TEXT SET " 
						+ match.getApi_Match().getAwayTeamStats().getPoints().get(0).getRaid_points().get(0).getRaidBounsPoints() + "\0");
				break;
			case "RAID_POINTS":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$Team1$txt_StatValue*GEOM*TEXT SET " 
						+ match.getApi_Match().getHomeTeamStats().getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$HeaderAll$txt_SubHead*GEOM*TEXT SET " 
						+ "RAID POINTS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$Team2$txt_StatValue*GEOM*TEXT SET " 
						+ match.getApi_Match().getAwayTeamStats().getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
				break;
			case "UNSUCCESSFUL_RAIDS":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$Team1$txt_StatValue*GEOM*TEXT SET " 
						+ match.getApi_Match().getHomeTeamStats().getRaids().get(0).getUnsuccessfulRaids() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$HeaderAll$txt_SubHead*GEOM*TEXT SET " 
						+ "UNSUCCESSFUL RAIDS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$Team2$txt_StatValue*GEOM*TEXT SET " 
						+ match.getApi_Match().getAwayTeamStats().getRaids().get(0).getUnsuccessfulRaids() + "\0");
				break;
			case "SUCCESSFUL_RAIDS":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$Team1$txt_StatValue*GEOM*TEXT SET " 
						+ match.getApi_Match().getHomeTeamStats().getRaids().get(0).getSuccessfulRaids() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$HeaderAll$txt_SubHead*GEOM*TEXT SET " 
						+ "SUCCESSFUL RAIDS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$Team2$txt_StatValue*GEOM*TEXT SET " 
						+ match.getApi_Match().getAwayTeamStats().getRaids().get(0).getSuccessfulRaids() + "\0");
				break;
			case "SUPER_RAIDS":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$Team1$txt_StatValue*GEOM*TEXT SET " 
						+ match.getApi_Match().getHomeTeamStats().getRaids().get(0).getSuperRaids() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$HeaderAll$txt_SubHead*GEOM*TEXT SET " 
						+ "SUPER RAIDS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$Team2$txt_StatValue*GEOM*TEXT SET " 
						+ match.getApi_Match().getAwayTeamStats().getRaids().get(0).getSuperRaids() + "\0");
				break;
			case "TACKLE_POINTS":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$Team1$txt_StatValue*GEOM*TEXT SET " 
						+ match.getApi_Match().getHomeTeamStats().getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$HeaderAll$txt_SubHead*GEOM*TEXT SET " 
						+ "TACKLE POINTS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$Team2$txt_StatValue*GEOM*TEXT SET " 
						+ match.getApi_Match().getAwayTeamStats().getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
				break;
			case "UNSUCCESSFUL_TACKLES":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$Team1$txt_StatValue*GEOM*TEXT SET " 
						+ match.getApi_Match().getHomeTeamStats().getTackles().get(0).getUnsuccessfulTackles() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$HeaderAll$txt_SubHead*GEOM*TEXT SET " 
						+ "UNSUCCESSFUL TACKLES" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$Team2$txt_StatValue*GEOM*TEXT SET " 
						+ match.getApi_Match().getAwayTeamStats().getTackles().get(0).getUnsuccessfulTackles() + "\0");
				break;
			case "SUCCESSFUL_TACKLES":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$Team1$txt_StatValue*GEOM*TEXT SET " 
						+ match.getApi_Match().getHomeTeamStats().getTackles().get(0).getSuccessfulTackles() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$HeaderAll$txt_SubHead*GEOM*TEXT SET " 
						+ "SUCCESSFUL TACKLES" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$Team2$txt_StatValue*GEOM*TEXT SET " 
						+ match.getApi_Match().getAwayTeamStats().getTackles().get(0).getSuccessfulTackles() + "\0");
				break;
			case "SUPER_TACKLE":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$Team1$txt_StatValue*GEOM*TEXT SET " 
						+ match.getApi_Match().getHomeTeamStats().getTackles().get(0).getSuperTackles() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$HeaderAll$txt_SubHead*GEOM*TEXT SET " 
						+ "SUPER TACKLES" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$TeamStats$Team2$txt_StatValue*GEOM*TEXT SET " 
						+ match.getApi_Match().getAwayTeamStats().getTackles().get(0).getSuperTackles() + "\0");
				break;
			}
			scorebug.setScorebug_last_h2h_top(scorebug.getScorebug_h2h_top());
		}
		return scorebug;
	}
	
	public ScoreBug populateScoreBugPointBreak(boolean is_this_updating, ScoreBug scorebug, PrintWriter print_writer,int which_side,Match match, 
			String selectedbroadcaster) throws IOException, InterruptedException, SAXException, ParserConfigurationException, FactoryConfigurationError {
		if (match == null) {
			System.out.println("ERROR: ScoreBug -> Match is null");
		} else {
			
			if(is_this_updating == false) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Header$Side" + which_side + "$select_SubHeaderStyle"
						+ "*FUNCTION*Omo*vis_con SET 1\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$select_Graphics"
						+ "*FUNCTION*Omo*vis_con SET 3\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$TeamStat$PlayerImage$select_Image"
						+ "*FUNCTION*Omo*vis_con SET 1\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$TeamStat$Data_Grp$Name_Grp$select_NamePosition"
						+ "*FUNCTION*Omo*vis_con SET 1\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Header$Side" + which_side + "$WithImage$txt_SubHead*GEOM*TEXT SET " 
						+ "POINTS BREAK-UP" + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$TeamStat$Data_Grp$Stats_Grp$select_StatNumber"
						+ "*FUNCTION*Omo*vis_con SET 3\0");
				for(int i=1;i<=3;i++) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$TeamStat$Data_Grp$Stats_Grp$3_Stats$" + i 
							+ "$select_Highlight*FUNCTION*Omo*vis_con SET 0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$TeamStat$Data_Grp$Stats_Grp$3_Stats$" + i 
							+ "$Dehighlight$Text$select_LineNumber*FUNCTION*Omo*vis_con SET 1\0");
					
					switch(scorebug.getScorebug_PointBreak()) {
					case KabaddiUtil.HOME:
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$TeamStat$Data_Grp$Stats_Grp$3_Stats$" + i 
								+ "$Dehighlight$Base$img_Base2*TEXTURE*IMAGE SET " + base_path2 + match.getHomeTeam().getTeamBadge() + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$TeamStat$Data_Grp$Stats_Grp$3_Stats$" + i 
								+ "$Dehighlight$Text$img_Text2*TEXTURE*IMAGE SET " + text_path2 + match.getHomeTeam().getTeamBadge() + "\0");
						break;
					case KabaddiUtil.AWAY:
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$TeamStat$Data_Grp$Stats_Grp$3_Stats$" + i 
								+ "$Dehighlight$Base$img_Base2*TEXTURE*IMAGE SET " + base_path2 + match.getAwayTeam().getTeamBadge() + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$TeamStat$Data_Grp$Stats_Grp$3_Stats$" + i 
								+ "$Dehighlight$Text$img_Text2*TEXTURE*IMAGE SET " + text_path2 + match.getAwayTeam().getTeamBadge() + "\0");
						break;
					}
				}
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$TeamStat$Data_Grp$Stats_Grp$3_Stats$1$Dehighlight"
						+ "$Text$2Line$txt_Title*GEOM*TEXT SET " + "RAIDS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$TeamStat$Data_Grp$Stats_Grp$3_Stats$2$Dehighlight"
						+ "$Text$2Line$txt_Title*GEOM*TEXT SET " + "TACKLES" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$TeamStat$Data_Grp$Stats_Grp$3_Stats$3$Dehighlight"
						+ "$Text$2Line$txt_Title*GEOM*TEXT SET " + "OTHERS" + "\0");
				
				switch(scorebug.getScorebug_PointBreak()) {
				case KabaddiUtil.HOME:
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$TeamStat$Data_Grp$Name_Grp$WithImage$txt_Name"
							+ "*GEOM*TEXT SET " + match.getHomeTeam().getTeamName1() + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$TeamStat$PlayerImage$Image$img_Player"
							+ "*TEXTURE*IMAGE SET " + mascot_infobar_left_path + match.getHomeTeam().getTeamBadge() + "\0");
					
					//MainBase
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$MainBaseGrp$Side" + which_side + "$img_base1*TEXTURE*IMAGE SET " 
							+ base_path1 + match.getHomeTeam().getTeamBadge() + "\0");
					break;
				case KabaddiUtil.AWAY:
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$TeamStat$Data_Grp$Name_Grp$WithImage$txt_Name"
							+ "*GEOM*TEXT SET " + match.getAwayTeam().getTeamName1() + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$TeamStat$PlayerImage$Image$img_Player"
							+ "*TEXTURE*IMAGE SET " + mascot_infobar_left_path + match.getAwayTeam().getTeamBadge() + "\0");
					
					//MainBase
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$MainBaseGrp$Side" + which_side + "$img_base1*TEXTURE*IMAGE SET " 
							+ base_path1 + match.getAwayTeam().getTeamBadge() + "\0");
					break;
				}
			}
			
			switch(scorebug.getScorebug_PointBreak()) {
			case KabaddiUtil.HOME:
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$TeamStat$Data_Grp$Stats_Grp$3_Stats$1$Dehighlight$Text$2Line$"
						+ "txt_StatValue*GEOM*TEXT SET " + match.getApi_Match().getHomeTeamStats().getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$TeamStat$Data_Grp$Stats_Grp$3_Stats$2$Dehighlight$Text$2Line$"
						+ "txt_StatValue*GEOM*TEXT SET " + match.getApi_Match().getHomeTeamStats().getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$TeamStat$Data_Grp$Stats_Grp$3_Stats$3$Dehighlight$Text$2Line$"
						+ "txt_StatValue*GEOM*TEXT SET " + (match.getApi_Match().getHomeTeamStats().getPoints().get(0).getExtra_points() + 
								match.getApi_Match().getHomeTeamStats().getPoints().get(0).getAll_out_points()) + "\0");
				break;
			case KabaddiUtil.AWAY:
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$TeamStat$Data_Grp$Stats_Grp$3_Stats$1$Dehighlight$Text$2Line$"
						+ "txt_StatValue*GEOM*TEXT SET " + match.getApi_Match().getAwayTeamStats().getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$TeamStat$Data_Grp$Stats_Grp$3_Stats$2$Dehighlight$Text$2Line$"
						+ "txt_StatValue*GEOM*TEXT SET " + match.getApi_Match().getAwayTeamStats().getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$TeamStat$Data_Grp$Stats_Grp$3_Stats$3$Dehighlight$Text$2Line$"
						+ "txt_StatValue*GEOM*TEXT SET " + (match.getApi_Match().getAwayTeamStats().getPoints().get(0).getExtra_points() + 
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
			List<PlayerStats> plyersStats = new ArrayList<PlayerStats>();
			
			if(is_this_updating == false) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Header$Side" + which_side + "$select_SubHeaderStyle"
						+ "*FUNCTION*Omo*vis_con SET 1\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$select_Graphics"
						+ "*FUNCTION*Omo*vis_con SET 0\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$PlayerStat$PlayerImage$select_Image"
						+ "*FUNCTION*Omo*vis_con SET 1\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Name_Grp$select_NamePosition"
						+ "*FUNCTION*Omo*vis_con SET 1\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Header$Side" + which_side + "$WithImage$txt_SubHead*GEOM*TEXT SET " 
						+ "DEFENDER STATS" + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$select_StatNumber"
						+ "*FUNCTION*Omo*vis_con SET 3\0");
				for(int i=1;i<=3;i++) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$" + i 
							+ "$select_Highlight*FUNCTION*Omo*vis_con SET 0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$" + i 
							+ "$Dehighlight$Text$select_LineNumber*FUNCTION*Omo*vis_con SET 1\0");
					
					switch(scorebug.getScorebug_Defender()) {
					case KabaddiUtil.HOME:
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$" + i 
								+ "$Dehighlight$Base$img_Base2*TEXTURE*IMAGE SET " + base_path2 + match.getHomeTeam().getTeamBadge() + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$" + i 
								+ "$Dehighlight$Text$img_Text2*TEXTURE*IMAGE SET " + text_path2 + match.getHomeTeam().getTeamBadge() + "\0");
						break;
					case KabaddiUtil.AWAY:
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$" + i 
								+ "$Dehighlight$Base$img_Base2*TEXTURE*IMAGE SET " + base_path2 + match.getAwayTeam().getTeamBadge() + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$" + i 
								+ "$Dehighlight$Text$img_Text2*TEXTURE*IMAGE SET " + text_path2 + match.getAwayTeam().getTeamBadge() + "\0");
						break;
					}
				}
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$1$Dehighlight"
						+ "$Text$2Line$txt_Title*GEOM*TEXT SET " + "TACKLES" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$2$Dehighlight"
						+ "$Text$2Line$txt_Title*GEOM*TEXT SET " + "TACKLE PTS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$3$Dehighlight"
						+ "$Text$2Line$txt_Title*GEOM*TEXT SET " + "TACKLE SR" + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Name_Grp$WithImage$txt_Name"
						+ "*GEOM*TEXT SET " + player.getFull_name() + "\0");
				
				switch(scorebug.getScorebug_Defender()) {
				case KabaddiUtil.HOME:
					plyersStats = match.getApi_Match().getHomeTeamStats().getPlayerStats();
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$PlayerStat$PlayerImage$Image$img_Player"
							+ "*TEXTURE*IMAGE SET " + photo_path + match.getHomeTeam().getTeamBadge() + SMALL_512 + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + "\0");
					
					//MainBase
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$MainBaseGrp$Side" + which_side + "$img_base1*TEXTURE*IMAGE SET " 
							+ base_path1 + match.getHomeTeam().getTeamBadge() + "\0");
					break;
				case KabaddiUtil.AWAY:
					plyersStats = match.getApi_Match().getAwayTeamStats().getPlayerStats();
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$PlayerStat$PlayerImage$Image$img_Player"
							+ "*TEXTURE*IMAGE SET " + photo_path + match.getAwayTeam().getTeamBadge() + SMALL_512 + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + "\0");
					
					//MainBase
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$MainBaseGrp$Side" + which_side + "$img_base1*TEXTURE*IMAGE SET " 
							+ base_path1 + match.getAwayTeam().getTeamBadge() + "\0");
					break;
				}
			}
			
			switch(scorebug.getScorebug_Defender()) {
			case KabaddiUtil.HOME: case KabaddiUtil.AWAY:
				for(PlayerStats plyrStat : plyersStats) {
					if(plyrStat.getPlayerId() == ApiPlayerId) {
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$1$Dehighlight$Text$2Line$"
								+ "txt_StatValue*GEOM*TEXT SET " + plyrStat.getTackles().get(0).getTotalTackles() + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$2$Dehighlight$Text$2Line$"
								+ "txt_StatValue*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$3$Dehighlight$Text$2Line$"
								+ "txt_StatValue*GEOM*TEXT SET -\0");
						if(plyrStat.getTackles().get(0).getTotalTackles() > 0) {
							double sr_val = (((double)plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() / 
									(double)plyrStat.getTackles().get(0).getTotalTackles()) * 100);
							
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Analytics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$3$Dehighlight$Text$2Line$"
									+ "txt_StatValue*GEOM*TEXT SET " + (sr_val > 0 ? (int)sr_val : "-") + "\0");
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
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Main$Normal$TopStats$FreeText$Team1$txt_StatValue*GEOM*TEXT SET " + freetext.getText1() + "\0");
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
	public ScoreBug populateScoreBugHomeTimeOut(boolean is_this_updating, ScoreBug scorebug, PrintWriter print_writer, String Photo, Match match, KabaddiService kabaddiservice, String selectedbroadcaster) 
			throws IOException, InterruptedException, SAXException, ParserConfigurationException, FactoryConfigurationError {
		if(is_this_updating == false) {
			
			print_writer.println("-1 CLOCK2*LIMIT SET NONE\0");
			print_writer.println("-1 CLOCK2 STOP\0");
			
			for(PlayerStats playr : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
				if(Integer.valueOf(playr.getPlayerId()) == scorebug.getTime_out_player()) {
					print_writer.println("-1 CLOCK2*TIME SET " + playr.getTime_off_court() + "\0");
					if(match.getClock().getMatchTimeStatus().equalsIgnoreCase(KabaddiUtil.START)) {
						print_writer.println("-1 CLOCK2 CONT\0");
					}
					break;
				}
			}
			
			Player player = kabaddiservice.getAllPlayer().stream().filter(plyrs -> Integer.valueOf(plyrs.getPlayerAPIId()) == 
					scorebug.getTime_out_player()).findAny().orElse(null);
			Team team = kabaddiservice.getTeams().stream().filter(tm -> tm.getTeamId() == player.getTeamId()).findAny().orElse(null);
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side1$select_Graphics*FUNCTION*Omo*vis_con SET 4\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side1$TimeOffCourt$Header$HeaderAll$txt_Name*GEOM*TEXT SET " + player.getFull_name().toUpperCase() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side1$TimeOffCourt$Header$HeaderAll$txt_SubHead*GEOM*TEXT SET " + "" + "\0");
			
			switch (Photo.toUpperCase()) {
			case "WITH_PHOTO":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side1$TimeOffCourt$Out$PlayerImage$img_Player*TEXTURE*IMAGE SET " 
						+ photo_path + team.getTeamBadge() + SMALL_512 + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				break;
			case "WITHOUT_PHOTO":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side1$TimeOffCourt$Out$PlayerImage$img_Player*TEXTURE*IMAGE SET " 
						+ mascot_infobar_left_path + team.getTeamBadge() + " \0");
				break;
			}
			
			//STATS
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side1$TimeOffCourt$Out$Stats_Grp$2_Stats$1$2Line$txt_Title*GEOM*TEXT SET RAID POINTS\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side1$TimeOffCourt$Out$Stats_Grp$2_Stats$2$2Line$txt_Title*GEOM*TEXT SET TIME OFF-COURT\0");
			
			for(PlayerStats plyrStat : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
				if(plyrStat.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team1$Side1$TimeOffCourt$Out$Stats_Grp$2_Stats$1$2Line$txt_StatValue*GEOM*TEXT SET " 
							+ plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
				}
			}
		}
		return scorebug;
	}
	public ScoreBug populateScoreBugAwayTimeOut(boolean is_this_updating, ScoreBug scorebug, PrintWriter print_writer, String Photo, Match match, KabaddiService kabaddiservice,String selectedbroadcaster) throws 
		IOException, InterruptedException, SAXException, ParserConfigurationException, FactoryConfigurationError {
		
		if(is_this_updating == false) {
			print_writer.println("-1 CLOCK2*LIMIT SET NONE\0");
			print_writer.println("-1 CLOCK2 STOP\0");
			
			for(PlayerStats playr : match.getApi_Match().getAwayTeamStats().getPlayerStats()) {
				if(Integer.valueOf(playr.getPlayerId()) == scorebug.getTime_out_player()) {
					print_writer.println("-1 CLOCK2*TIME SET " + playr.getTime_off_court() + "\0");
					if(match.getClock().getMatchTimeStatus().equalsIgnoreCase(KabaddiUtil.START)) {
						print_writer.println("-1 CLOCK2 CONT\0");
					}
					break;
				}
			}
			
			Player player = kabaddiservice.getAllPlayer().stream().filter(plyrs -> Integer.valueOf(plyrs.getPlayerAPIId()) == 
					scorebug.getTime_out_player()).findAny().orElse(null);
			Team team = kabaddiservice.getTeams().stream().filter(tm -> tm.getTeamId() == player.getTeamId()).findAny().orElse(null);
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side1$select_Graphics*FUNCTION*Omo*vis_con SET 4\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side1$TimeOffCourt$Header$HeaderAll$txt_Name*GEOM*TEXT SET " + player.getFull_name().toUpperCase() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side1$TimeOffCourt$Header$HeaderAll$txt_SubHead*GEOM*TEXT SET " + "" + "\0");
			
			switch (Photo.toUpperCase()) {
			case "WITH_PHOTO":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side1$TimeOffCourt$Out$PlayerImage$img_Player*TEXTURE*IMAGE SET " 
						+ photo_path + team.getTeamBadge() + SMALL_512 + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				break;
			case "WITHOUT_PHOTO":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side1$TimeOffCourt$Out$PlayerImage$img_Player*TEXTURE*IMAGE SET " 
						+ mascot_infobar_left_path + team.getTeamBadge() + " \0");
				break;
			}
			
			//STATS
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side1$TimeOffCourt$Out$Stats_Grp$2_Stats$1$2Line$txt_Title*GEOM*TEXT SET RAID POINTS\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side1$TimeOffCourt$Out$Stats_Grp$2_Stats$2$2Line$txt_Title*GEOM*TEXT SET TIME OFF-COURT\0");
			
			for(PlayerStats plyrStat : match.getApi_Match().getAwayTeamStats().getPlayerStats()) {
				if(plyrStat.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Infobar$Normal$All_Graphics$Team2$Side1$TimeOffCourt$Out$Stats_Grp$2_Stats$1$2Line$txt_StatValue*GEOM*TEXT SET " 
							+ plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
				}
			}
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
	public void populateTimeOut(PrintWriter print_writer, String selectedbroadcaster) {
		
		print_writer.println("-1 CLOCK3 STOP\0");
		print_writer.println("-1 CLOCK3*DIRECTION SET DOWN\0");
		print_writer.println("-1 CLOCK3*TIME SET 90\0");
	}
	
	public void populatePointsTableMini(PrintWriter print_writer,String viz_scene,String option,List<LeagueTeam> points_table,Match match,
			String selectedbroadcaster, KabaddiService kabaddiService, int whichSide) throws InterruptedException, IOException
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		} else {
			
			String cout ="";
			int row_id=0; 
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$Header$txt_Head*GEOM*TEXT SET POINTS TABLE\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line1$select_DataType"
					+ "*FUNCTION*Omo*vis_con SET 0\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line1$Tilte$txt_StatValue1*GEOM*TEXT SET " + "P" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line1$Tilte$txt_StatValue2*GEOM*TEXT SET " + "W" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line1$Tilte$txt_StatValue3*GEOM*TEXT SET " + "L" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line1$Tilte$txt_StatValue4*GEOM*TEXT SET " + "SD" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line1$Tilte$txt_StatValue5*GEOM*TEXT SET " + "PTS" + "\0");
			
			for(int i=0;i<=points_table.size()-1;i++) {
				row_id = row_id + 1;
				if(row_id <=8) {
					switch (option) {
					case "Highlight":
						if(points_table.get(i).getTeamName().equalsIgnoreCase(match.getHomeTeam().getTeamBadge()) || 
								points_table.get(i).getTeamName().equalsIgnoreCase(match.getAwayTeam().getTeamBadge())) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType"
									+ "*FUNCTION*Omo*vis_con SET 2\0");
							cout = "Highlight";
						}else {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType"
									+ "*FUNCTION*Omo*vis_con SET 1\0");
							cout = "DeHighlight";
						}
						break;

					default:
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType"
								+ "*FUNCTION*Omo*vis_con SET 1\0");
						cout = "DeHighlight";
						break;
					}
					
					
					if(points_table.get(i).getQualifiedStatus().trim().equalsIgnoreCase("Q")) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
								+ cout + "$select_Qualify*FUNCTION*Omo*vis_con SET 1\0");
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
								+ cout + "$select_Qualify*FUNCTION*Omo*vis_con SET 0\0");
					}
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
							+ cout + "$Name$txt_Rank*GEOM*TEXT SET " + (i+1) + "\0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
							+ cout + "$Name$AsItStands*ACTIVE SET 0\0");
					
					for(Team tm : kabaddiService.getTeams()) {
						if(tm.getTeamBadge().equalsIgnoreCase(points_table.get(i).getTeamName())) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
									+ cout + "$Name$txt_Name*GEOM*TEXT SET " + tm.getTeamName4() + "\0");
							if(cout.equalsIgnoreCase("Highlight")) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
										+ cout + "$Name$img_Base2*TEXTURE*IMAGE SET " + base_path2 + tm.getTeamBadge() + "\0");
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
										+ cout + "$Name$img_Text2*TEXTURE*IMAGE SET " + text_path2 + tm.getTeamBadge() + "\0");
								
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
										+ cout + "$Points$img_Base1*TEXTURE*IMAGE SET " + base_path1 + tm.getTeamBadge() + "\0");
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
										+ cout + "$Points$img_Text1*TEXTURE*IMAGE SET " + text_path1 + tm.getTeamBadge() + "\0");
							}else {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
										+ cout + "$Name$img_Base1*TEXTURE*IMAGE SET " + base_path1 + tm.getTeamBadge() + "\0");
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
										+ cout + "$Name$img_Text1*TEXTURE*IMAGE SET " + text_path1 + tm.getTeamBadge() + "\0");
							}
						}
					}
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
							+ cout + "$Points$txt_StatValue1*GEOM*TEXT SET " + points_table.get(i).getPlayed() + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
							+ cout + "$Points$txt_StatValue2*GEOM*TEXT SET " + points_table.get(i).getWon() + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
							+ cout + "$Points$txt_StatValue3*GEOM*TEXT SET " + points_table.get(i).getLost() + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
							+ cout + "$Points$txt_StatValue4*GEOM*TEXT SET " + points_table.get(i).getGD() + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
							+ cout + "$Points$txt_StatValue5*GEOM*TEXT SET " + points_table.get(i).getPoints() + "\0");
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
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$Header$txt_Head*GEOM*TEXT SET AS IT STANDS\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line1$select_DataType"
					+ "*FUNCTION*Omo*vis_con SET 0\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line1$Tilte$txt_StatValue1*GEOM*TEXT SET " + "P" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line1$Tilte$txt_StatValue2*GEOM*TEXT SET " + "W" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line1$Tilte$txt_StatValue3*GEOM*TEXT SET " + "L" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line1$Tilte$txt_StatValue4*GEOM*TEXT SET " + "SD" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line1$Tilte$txt_StatValue5*GEOM*TEXT SET " + "PTS" + "\0");
			
			
			for(int i=0;i<=new_points_table.size()-1;i++) {
				row_id = row_id + 1;
				if(row_id <=8) {
					for(int j=0;j<=points_table.size()-1;j++) {
						//System.out.println("NEW : " + new_points_table.get(j).getTeamName() +  " - " + j);
						if(points_table.get(j).getTeamName().equalsIgnoreCase(new_points_table.get(i).getTeamName())) {
							if(i<j) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
										+ "DeHighlight$Name$AsItStands$select_Status*FUNCTION*Omo*vis_con SET 0\0");
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
										+ "Highlight$Name$AsItStands$select_Status*FUNCTION*Omo*vis_con SET 0\0");
							}else if(i>j) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
										+ "DeHighlight$Name$AsItStands$select_Status*FUNCTION*Omo*vis_con SET 2\0");
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
										+ "Highlight$Name$AsItStands$select_Status*FUNCTION*Omo*vis_con SET 2\0");
							}else if(i==j) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
										+ "DeHighlight$Name$AsItStands$select_Status*FUNCTION*Omo*vis_con SET 1\0");
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
										+ "Highlight$Name$AsItStands$select_Status*FUNCTION*Omo*vis_con SET 1\0");
							}
						}
					}
					
					
					if(new_points_table.get(i).getTeamName().equalsIgnoreCase(match.getHomeTeam().getTeamBadge()) || 
							new_points_table.get(i).getTeamName().equalsIgnoreCase(match.getAwayTeam().getTeamBadge())) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType"
								+ "*FUNCTION*Omo*vis_con SET 2\0");
						cout = "Highlight";
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType"
								+ "*FUNCTION*Omo*vis_con SET 1\0");
						cout = "DeHighlight";
					}
					
					if(new_points_table.get(i).getQualifiedStatus().trim().equalsIgnoreCase("Q")) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
								+ cout + "$select_Qualify*FUNCTION*Omo*vis_con SET 1\0");
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
								+ cout + "$select_Qualify*FUNCTION*Omo*vis_con SET 0\0");
					}
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
							+ cout + "$Name$txt_Rank*GEOM*TEXT SET " + (i+1) + "\0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
							+ cout + "$Name$AsItStands*ACTIVE SET 1\0");
					
					for(Team tm : kabaddiService.getTeams()) {
						if(tm.getTeamBadge().equalsIgnoreCase(new_points_table.get(i).getTeamName())) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
									+ cout + "$Name$txt_Name*GEOM*TEXT SET " + tm.getTeamName4() + "\0");
							if(cout.equalsIgnoreCase("Highlight")) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
										+ cout + "$Name$img_Base2*TEXTURE*IMAGE SET " + base_path2 + tm.getTeamBadge() + "\0");
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
										+ cout + "$Name$img_Text2*TEXTURE*IMAGE SET " + text_path2 + tm.getTeamBadge() + "\0");
								
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
										+ cout + "$Points$img_Base1*TEXTURE*IMAGE SET " + base_path1 + tm.getTeamBadge() + "\0");
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
										+ cout + "$Points$img_Text1*TEXTURE*IMAGE SET " + text_path1 + tm.getTeamBadge() + "\0");
							}else {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
										+ cout + "$Name$img_Base1*TEXTURE*IMAGE SET " + base_path1 + tm.getTeamBadge() + "\0");
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
										+ cout + "$Name$img_Text1*TEXTURE*IMAGE SET " + text_path1 + tm.getTeamBadge() + "\0");
							}
						}
					}
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
							+ cout + "$Points$txt_StatValue1*GEOM*TEXT SET " + new_points_table.get(i).getPlayed() + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
							+ cout + "$Points$txt_StatValue2*GEOM*TEXT SET " + new_points_table.get(i).getWon() + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
							+ cout + "$Points$txt_StatValue3*GEOM*TEXT SET " + new_points_table.get(i).getLost() + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
							+ cout + "$Points$txt_StatValue4*GEOM*TEXT SET " + new_points_table.get(i).getGD() + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Standings$All$Line" + (row_id+1) + "$select_DataType$" 
							+ cout + "$Points$txt_StatValue5*GEOM*TEXT SET " + new_points_table.get(i).getPoints() + "\0");
					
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
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
					+ "*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Select_Bottom"
					+ "*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$LeftSide$Side1$Select_LeftSide"
					+ "*FUNCTION*Omo*vis_con SET 2\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$RightSide$Side1$Select_RightSide"
					+ "*FUNCTION*Omo*vis_con SET 2\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Back_All$Main_Base_grp$Select_TLogo"
					+ "*FUNCTION*Omo*vis_con SET 1\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
					+ "$MatchID$Header$txt_Text01*GEOM*TEXT SET " + match.getTournament() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
					+ "$MatchID$Header$Img_Text02*GEOM*TEXT SET " + match.getMatchIdent() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
					+ "$MatchID$Data_Grp$CenterDataAll$Txt_VS*GEOM*TEXT SET vs\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
					+ "$MatchID$Data_Grp$CenterDataAll$Txt_Score*GEOM*TEXT SET\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
					+ "$MatchID$Data_Grp$LeftDataAll$Img_Logo*TEXTURE*IMAGE SET " + logo_path + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
					+ "$MatchID$Data_Grp$RightDataAll$Img_Logo*TEXTURE*IMAGE SET " + logo_path + match.getAwayTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$LeftSide$Side1"
					+ "$HomeMascot*TEXTURE*IMAGE SET " + mascot_left_path + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$RightSide$Side1"
					+ "$HomeMascot*TEXTURE*IMAGE SET " + mascot_right_path + match.getAwayTeam().getTeamBadge() + "\0");
			
//			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Select_Bottom$Option3"
//					+ "$txt_Info*GEOM*TEXT SET " + match.getHomeTeam().getTeamName2() + "\r\n"
//							+ match.getHomeTeam().getTeamName3() + "\0");
//			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Select_Bottom$Option3"
//					+ "$txt_Info02*GEOM*TEXT SET " + match.getAwayTeam().getTeamName2() + "\r\n"
//							+ match.getAwayTeam().getTeamName3() + "\0");
//			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Select_Bottom$Option3"
//					+ "$txt_Info03*GEOM*TEXT SET \0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Select_Bottom$txt_Info"
					+ "*GEOM*TEXT SET SPORTS UNIVERSITY OF HARYANA\0");
		}
	}
	public void populateFFScoreLine(PrintWriter print_writer,String viz_scene, Match match, String session_selected_broadcaster,List<VariousText> vt) throws InterruptedException, IOException, SAXException, ParserConfigurationException, FactoryConfigurationError
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
					+ "*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Select_Bottom"
					+ "*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$LeftSide$Side1$Select_LeftSide"
					+ "*FUNCTION*Omo*vis_con SET 2\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$RightSide$Side1$Select_RightSide"
					+ "*FUNCTION*Omo*vis_con SET 2\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Back_All$Main_Base_grp$Select_TLogo"
					+ "*FUNCTION*Omo*vis_con SET 1\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
					+ "$MatchID$Header$txt_Text01*GEOM*TEXT SET " + match.getTournament() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
					+ "$MatchID$Header$Img_Text02*GEOM*TEXT SET " + match.getMatchIdent() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
					+ "$MatchID$Data_Grp$CenterDataAll$Txt_VS*GEOM*TEXT SET vs\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
					+ "$MatchID$Data_Grp$CenterDataAll$Txt_Score*GEOM*TEXT SET " + 
					match.getHomeTeamScore() + "-" + match.getAwayTeamScore() + "\0");
			
			if(match.getHomeTeamScore() > match.getAwayTeamScore()) {
				print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$LeftSide$Side1$Select_LeftSide"
						+ "*FUNCTION*Omo*vis_con SET 3\0");
			}else if(match.getHomeTeamScore() < match.getAwayTeamScore()) {
				print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$RightSide$Side1$Select_RightSide"
						+ "*FUNCTION*Omo*vis_con SET 3\0");
			}
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
					+ "$MatchID$Data_Grp$LeftDataAll$Img_Logo*TEXTURE*IMAGE SET " + logo_path + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
					+ "$MatchID$Data_Grp$RightDataAll$Img_Logo*TEXTURE*IMAGE SET " + logo_path + match.getAwayTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$LeftSide$Side1"
					+ "$Mascot$HomeMascot*TEXTURE*IMAGE SET " + mascot_left_path + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$RightSide$Side1"
					+ "$Mascot$HomeMascot*TEXTURE*IMAGE SET " + mascot_right_path + match.getAwayTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$LeftSide$Side1"
					+ "$Mascot_Big$HomeMascot*TEXTURE*IMAGE SET " + mascot_left_path + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$RightSide$Side1"
					+ "$Mascot_Big$HomeMascot*TEXTURE*IMAGE SET " + mascot_right_path + match.getAwayTeam().getTeamBadge() + "\0");
			
			if(match.getClock().getMatchHalves().equalsIgnoreCase(KabaddiUtil.FIRST)) {
				print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Select_Bottom$txt_Info02"
						+ "*GEOM*TEXT SET FIRST HALF\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase(KabaddiUtil.SECOND)) {
				print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Select_Bottom$txt_Info02"
						+ "*GEOM*TEXT SET SECOND HALF\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("extra1")) {
				print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Select_Bottom$txt_Info02"
						+ "*GEOM*TEXT SET TIE BREAKER\0");
				
				for(VariousText vartext : vt) {
					if(vartext.getVariousType().equalsIgnoreCase("ScoreLineScore") && vartext.getUseThis().toUpperCase().equalsIgnoreCase(KabaddiUtil.YES)) {
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
								+ "$MatchID$Data_Grp$CenterDataAll$Txt_Score*GEOM*TEXT SET " + 
								vartext.getVariousText() + "(" + match.getHomeTeamScore() + ") - " + 
								vartext.getVariousText() + "(" + match.getAwayTeamScore() + ")" + "\0");
					}
				}
				
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("extra2")) {
				print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Select_Bottom$txt_Info02"
						+ "*GEOM*TEXT SET GOLDEN RAID\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("half")) {
				print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Select_Bottom$txt_Info02"
						+ "*GEOM*TEXT SET HALF TIME\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("full")) {
				print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Select_Bottom$txt_Info02"
						+ "*GEOM*TEXT SET FULL TIME\0");
			}
		}
		
		for(VariousText vartext : vt) {
			if(vartext.getVariousType().equalsIgnoreCase("FFScoreLineFooter") && vartext.getUseThis().toUpperCase().equalsIgnoreCase(KabaddiUtil.YES)) {
				print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Select_Bottom$txt_Info02"
						+ "*GEOM*TEXT SET " + vartext.getVariousText() + "\0");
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
			
			
			if(fixture.getMatchnumber() <= 9) {
				name = "MATCH " + fixture.getMatchnumber();
			}else {
				name = fixture.getMatchfilename();
			}
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
					+ "*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Select_Bottom"
					+ "*FUNCTION*Omo*vis_con SET 3\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$LeftSide$Side1$Select_LeftSide"
					+ "*FUNCTION*Omo*vis_con SET 2\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$RightSide$Side1$Select_RightSide"
					+ "*FUNCTION*Omo*vis_con SET 2\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Back_All$Main_Base_grp$Select_TLogo"
					+ "*FUNCTION*Omo*vis_con SET 1\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
					+ "$MatchID$Header$txt_Text01*GEOM*TEXT SET " + match.getTournament() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
					+ "$MatchID$Data_Grp$CenterDataAll$Txt_VS*GEOM*TEXT SET vs\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
					+ "$MatchID$Data_Grp$CenterDataAll$Txt_Score*GEOM*TEXT SET \0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
					+ "$MatchID$Data_Grp$LeftDataAll$Img_Logo*TEXTURE*IMAGE SET " + logo_path + fixture.getHome_Team().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
					+ "$MatchID$Data_Grp$RightDataAll$Img_Logo*TEXTURE*IMAGE SET " + logo_path + fixture.getAway_Team().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$LeftSide$Side1"
					+ "$HomeMascot*TEXTURE*IMAGE SET " + mascot_left_path + fixture.getHome_Team().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$RightSide$Side1"
					+ "$HomeMascot*TEXTURE*IMAGE SET " + mascot_right_path + fixture.getAway_Team().getTeamBadge() + "\0");
			
//			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$txt_Info"
//					+ "*GEOM*TEXT SET " + ground.get(fixture.getVenue()-1).getFullname() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
					+ "$MatchID$Header$Img_Text02*GEOM*TEXT SET " + name + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Option4$txt_Info02"
					+ "*GEOM*TEXT SET SPORTS UNIVERSITY OF HARYANA\0");
			
			Calendar cal = Calendar.getInstance();
			cal.add(Calendar.DATE, +1);
			Date =  new SimpleDateFormat("dd-MM-yyyy").format(cal.getTime());
			if(fixture.getDate().equalsIgnoreCase(Date)) {
				if(withOrWithoutTime.equalsIgnoreCase("WITHOUT_TIME")) {
					print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Option4$txt_Info"
							+ "*GEOM*TEXT SET TOMORROW\0");
				}else if(withOrWithoutTime.equalsIgnoreCase("WITH_TIME")){
					print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Option4$txt_Info"
							+ "*GEOM*TEXT SET " + "TOMORROW AT (" + fixture.getTime() + " LOCAL TIME)\0");
				}
			}else {
				cal.add(Calendar.DATE, -1);
				Date =  new SimpleDateFormat("dd-MM-yyyy").format(cal.getTime());
				if(fixture.getDate().equalsIgnoreCase(Date)) {
					if(withOrWithoutTime.equalsIgnoreCase("WITHOUT_TIME")) {
						print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Option4$txt_Info"
								+ "*GEOM*TEXT SET " + "COMING UP NEXT" + "\0");
					}else if(withOrWithoutTime.equalsIgnoreCase("WITH_TIME")){
						print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Option4$txt_Info"
								+ "*GEOM*TEXT SET " + "COMING UP AT (" + fixture.getTime() + " LOCAL TIME)\0");
					}
				}else {
					if(withOrWithoutTime.equalsIgnoreCase("WITHOUT_TIME")) {
						print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Option4$txt_Info"
								+ "*GEOM*TEXT SET " + KabaddiFunctions.ordinal(Integer.valueOf(fixture.getDate().split("-")[0].replaceFirst("0", ""))) + " " + 
								Month.of(Integer.valueOf(fixture.getDate().split("-")[1])) + "\0");
					}else if(withOrWithoutTime.equalsIgnoreCase("WITH_TIME")){
						print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Option4$txt_Info"
								+ "*GEOM*TEXT SET " + KabaddiFunctions.ordinal(Integer.valueOf(fixture.getDate().split("-")[0].replaceFirst("0", ""))) + " " + 
								Month.of(Integer.valueOf(fixture.getDate().split("-")[1])) + " AT (" + fixture.getTime() + " LOCAL TIME)\0");
						
					}
				}
			}
		}
	}
//	public void populateLtTodayTopPerformer(PrintWriter print_writer,String viz_scene, String whichType, Match match, KabaddiService kabaddiService, Configurations config, int whichSide) throws StreamReadException, DatabindException, IOException {
//		if (match == null) {
//			this.status = "ERROR: Match is null";
//		}else {
//			PlayerInfo playerInfo = new PlayerInfo();
//			playerInfo = new ObjectMapper().readValue(new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.SOURCE_DIRECTORY + "playerinfo" + 
//					KabaddiUtil.JSON_EXTENSION), PlayerInfo.class);
//			Team team = null;
//			
//			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$All_Graphics$Header$select_Header*FUNCTION*Omo*vis_con SET 1\0");
//			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Header$HeaderOut$Maxsize$txt_SubHead*GEOM*TEXT SET " + "TODAY" + " \0");
//			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$MainBaseGrp$img_base1*TEXTURE*IMAGE SET " + base_path1 + "TLogo" + " \0");
//			
//			switch(whichType.toUpperCase()) {
//			case "RAIDER":
//				team = null;
//				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Header$HeaderOut$Maxsize$txt_Header*GEOM*TEXT SET " + "TOP RAIDERS" + " \0");
//				for(int i=0; i<3; i++) {
//					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$select_Highlight*FUNCTION*Omo*vis_con SET 0\0");
//					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$Dehighlight$select_LineNumber*FUNCTION*Omo*vis_con SET 1\0");
//					
//					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$txt_Rank*GEOM*TEXT SET " + (i+1) + " \0");
//					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$Dehighlight$2Line$txt_Title*GEOM*TEXT SET RAID POINTS\0");
//					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$Dehighlight$2Line$txt_StatValue*GEOM*TEXT SET " + playerInfo.getRaiderStat().get(i).getRaidPoints() + "\0");
//					
//					for(Player plyr : kabaddiService.getAllPlayer()) {
//						if(Integer.parseInt(plyr.getPlayerAPIId()) == playerInfo.getRaiderStat().get(i).getRaiderId()) {
//							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$txt_Name*GEOM*TEXT SET " + plyr.getTicker_name() + " \0");
//							for(Team tm : kabaddiService.getTeams()) {
//								if(tm.getTeamId() == plyr.getTeamId()) {
//									team = tm;
//									break;
//								}
//							}
//							
//							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$Dehighlight$img_Base2*TEXTURE*IMAGE SET " + base_path2 +  team.getTeamBadge() + " \0");
//							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$Dehighlight$img_Text2*TEXTURE*IMAGE SET " + text_path2 +  team.getTeamBadge() + " \0");
//							
//							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$img_Text1*TEXTURE*IMAGE SET " + text_path1 + "TLogo" + " \0");
//							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$ImageGrp$img_Logos*TEXTURE*IMAGE SET " + logo_path +  team.getTeamBadge() + " \0");
//							
//							if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
//								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$ImageGrp$img_Player*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() 
//										+ SMALL_512 + plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
//							} else {
//								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$ImageGrp$img_Player*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() 
//										+ local_photo_path + team.getTeamBadge()  + SMALL_512 + plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION+ " \0");
//							}
//							
//							break;
//						}
//					}
//				}
//				break;
//			case "DEFENDER":
//				team = null;
//				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Header$HeaderOut$Maxsize$txt_Header*GEOM*TEXT SET " + "TOP DEFENDERS" + " \0");
//				for(int i=0; i<3; i++) {
//					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$select_Highlight*FUNCTION*Omo*vis_con SET 0\0");
//					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$Dehighlight$select_LineNumber*FUNCTION*Omo*vis_con SET 1\0");
//					
//					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$txt_Rank*GEOM*TEXT SET " + (i+1) + " \0");
//					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$Dehighlight$2Line$txt_Title*GEOM*TEXT SET TACKLE POINTS\0");
//					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$Dehighlight$2Line$txt_StatValue*GEOM*TEXT SET " 
//							+ playerInfo.getDefenderStat().get(i).getTacklePoints() + "\0");
//					
//					for(Player plyr : kabaddiService.getAllPlayer()) {
//						if(Integer.parseInt(plyr.getPlayerAPIId()) == playerInfo.getDefenderStat().get(i).getDefenderId()) {
//							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$txt_Name*GEOM*TEXT SET " + plyr.getTicker_name() + " \0");
//							for(Team tm : kabaddiService.getTeams()) {
//								if(tm.getTeamId() == plyr.getTeamId()) {
//									team = tm;
//									break;
//								}
//							}
//							
//							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$Dehighlight$img_Base2*TEXTURE*IMAGE SET " + base_path2 +  team.getTeamBadge() + " \0");
//							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$Dehighlight$img_Text2*TEXTURE*IMAGE SET " + text_path2 +  team.getTeamBadge() + " \0");
//							
//							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$img_Text1*TEXTURE*IMAGE SET " + text_path1 + "TLogo" + " \0");
//							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$ImageGrp$img_Logos*TEXTURE*IMAGE SET " + logo_path +  team.getTeamBadge() + " \0");
//							
//							if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
//								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$ImageGrp$img_Player*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() 
//										+ SMALL_512 + plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
//							} else {
//								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$ImageGrp$img_Player*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() 
//										+ local_photo_path + team.getTeamBadge()  + SMALL_512 + plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION+ " \0");
//							}
//							break;
//						}
//					}
//				}
//				break;
//			}
//		}
//	}
	
	public void populateLtTodayTopPerformer(PrintWriter print_writer,String viz_scene, String whichType, Match match, KabaddiService kabaddiService, Configurations config, int whichSide) throws StreamReadException, DatabindException, IOException {
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			//List<PlayerPreMatchData> playerPreMatchDataList =  KabaddiFunctions.getPlayerPreMatchData(match, kabaddiService);
			//List<PlayerPreMatchData> pastAndCurrData = KabaddiFunctions.getPastAndCurrentMatchData(playerPreMatchData, match, kabaddiService);
			List<PlayerPreMatchData> playerInMatchDataList =  KabaddiFunctions.getInMatchPlayerData(match, kabaddiService);
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$All_Graphics$Header$select_Header*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Header$HeaderOut$Maxsize$txt_SubHead*GEOM*TEXT SET THIS MATCH\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$MainBaseGrp$img_base1*TEXTURE*IMAGE SET " + base_path1 +  "TLogo" + " \0");
			
			Team team = null;
			switch(whichType.toUpperCase()) {
			case "RAIDER":
				team = null;
				Collections.sort(playerInMatchDataList, new KabaddiFunctions.raidPointComparator());
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Header$HeaderOut$Maxsize$txt_Header*GEOM*TEXT SET " + "TOP RAIDERS" + " \0");
				for(int i=0; i<3; i++) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$select_Highlight*FUNCTION*Omo*vis_con SET 0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$Dehighlight$select_LineNumber*FUNCTION*Omo*vis_con SET 1\0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$txt_Rank*GEOM*TEXT SET " + (i+1) + " \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$txt_Name*GEOM*TEXT SET " 
							+ playerInMatchDataList.get(i).getPlayer().getTicker_name() + " \0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$Dehighlight$2Line$txt_Title*GEOM*TEXT SET RAID POINTS\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$Dehighlight$2Line$txt_StatValue*GEOM*TEXT SET " 
							+ playerInMatchDataList.get(i).getTotalRaidPoints() + "\0");
					
					for(Team tm : kabaddiService.getTeams()) {
						if(Integer.valueOf(tm.getTeamApiId()) == playerInMatchDataList.get(i).getTeamId()) {
							team = tm;
							break;
						}
					}
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$Dehighlight$img_Base2*TEXTURE*IMAGE SET " + base_path2 +  team.getTeamBadge() + " \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$Dehighlight$img_Text2*TEXTURE*IMAGE SET " + text_path2 +  team.getTeamBadge() + " \0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$img_Text1*TEXTURE*IMAGE SET " + text_path1 +  "TLogo" + " \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$ImageGrp$img_Logos*TEXTURE*IMAGE SET " + logo_path +  team.getTeamBadge() + " \0");
					
					if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$ImageGrp$img_Player*TEXTURE*IMAGE SET " + photo_path 
								+ team.getTeamBadge() + SMALL_512 + playerInMatchDataList.get(i).getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
					} else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$ImageGrp$img_Player*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() 
								+ local_photo_path + team.getTeamBadge()  + SMALL_512 + playerInMatchDataList.get(i).getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION+ " \0");
					}
				}
				break;
			case "DEFENDER":
				team = null;
				Collections.sort(playerInMatchDataList, new KabaddiFunctions.tacklePointComparator());
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Header$HeaderOut$Maxsize$txt_Header*GEOM*TEXT SET " + "TOP DEFENDERS" + " \0");
				for(int i=0; i<3; i++) {
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$select_Highlight*FUNCTION*Omo*vis_con SET 0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$Dehighlight$select_LineNumber*FUNCTION*Omo*vis_con SET 1\0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$txt_Rank*GEOM*TEXT SET " + (i+1) + " \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$txt_Name*GEOM*TEXT SET " 
							+ playerInMatchDataList.get(i).getPlayer().getTicker_name() + " \0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$Dehighlight$2Line$txt_Title*GEOM*TEXT SET TACKLE POINTS\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$Dehighlight$2Line$txt_StatValue*GEOM*TEXT SET " 
							+ playerInMatchDataList.get(i).getTotalTacklePoints() + "\0");
					
					for(Team tm : kabaddiService.getTeams()) {
						if(Integer.valueOf(tm.getTeamApiId()) == playerInMatchDataList.get(i).getTeamId()) {
							team = tm;
							break;
						}
					}
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$Dehighlight$img_Base2*TEXTURE*IMAGE SET " + base_path2 +  team.getTeamBadge() + " \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$Dehighlight$img_Text2*TEXTURE*IMAGE SET " + text_path2 +  team.getTeamBadge() + " \0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$img_Text1*TEXTURE*IMAGE SET " + text_path1 +  "TLogo" + " \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$ImageGrp$img_Logos*TEXTURE*IMAGE SET " + logo_path +  team.getTeamBadge() + " \0");
					
					if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$ImageGrp$img_Player*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() 
								+ SMALL_512 + playerInMatchDataList.get(i).getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
					} else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$ImageGrp$img_Player*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() 
								+ local_photo_path + team.getTeamBadge()  + SMALL_512 + playerInMatchDataList.get(i).getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION+ " \0");
					}
				}
				break;
			}
		}
	}
	
	public void populateLtLeaderBoard(PrintWriter print_writer,List<PlayerPreMatchData> playerPreMatchData,String viz_scene, String whichType, String showData, Match match, KabaddiService kabaddiService, Configurations config, int whichSide) {
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			
			List<PlayerPreMatchData> pastAndCurrData = new ArrayList<PlayerPreMatchData>();
			//List<PlayerPreMatchData> playerPreMatchDataList =  KabaddiFunctions.getPlayerPreMatchData(match, kabaddiService);
			if(showData.equalsIgnoreCase("WITHOUT_CUR")) {
				pastAndCurrData = playerPreMatchData;
				
			}else if(showData.equalsIgnoreCase("WITH_CUR")) {
				pastAndCurrData = KabaddiFunctions.getPastAndCurrentMatchData(playerPreMatchData, match, kabaddiService);
				
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$All_Graphics$Header$select_Header*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Header$HeaderOut$Maxsize$txt_SubHead*GEOM*TEXT SET " + match.getTournament() + " \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$MainBaseGrp$img_base1*TEXTURE*IMAGE SET " + base_path1 +  "TLogo" + " \0");
			
			Team team = null;
			switch(whichType.toUpperCase()) {
			case "RAIDER":
				team = null;
				Collections.sort(pastAndCurrData, new KabaddiFunctions.raidPointComparator());
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Header$HeaderOut$Maxsize$txt_Header*GEOM*TEXT SET " + "TOP RAIDERS" + " \0");
				for(int i=0; i<3; i++) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$select_Highlight*FUNCTION*Omo*vis_con SET 0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$Dehighlight$select_LineNumber*FUNCTION*Omo*vis_con SET 1\0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$txt_Rank*GEOM*TEXT SET " + (i+1) + " \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$txt_Name*GEOM*TEXT SET " 
							+ pastAndCurrData.get(i).getPlayer().getTicker_name() + " \0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$Dehighlight$2Line$txt_Title*GEOM*TEXT SET RAID POINTS\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$Dehighlight$2Line$txt_StatValue*GEOM*TEXT SET " 
							+ pastAndCurrData.get(i).getTotalRaidPoints() + "\0");
					
					for(Team tm : kabaddiService.getTeams()) {
						if(Integer.valueOf(tm.getTeamApiId()) == pastAndCurrData.get(i).getTeamId()) {
							team = tm;
							break;
						}
					}
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$Dehighlight$img_Base2*TEXTURE*IMAGE SET " + base_path2 +  team.getTeamBadge() + " \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$Dehighlight$img_Text2*TEXTURE*IMAGE SET " + text_path2 +  team.getTeamBadge() + " \0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$img_Text1*TEXTURE*IMAGE SET " + text_path1 +  "TLogo" + " \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$ImageGrp$img_Logos*TEXTURE*IMAGE SET " + logo_path +  team.getTeamBadge() + " \0");
					
					if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$ImageGrp$img_Player*TEXTURE*IMAGE SET " + photo_path 
								+ team.getTeamBadge() + SMALL_512 + pastAndCurrData.get(i).getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
					} else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$ImageGrp$img_Player*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() 
								+ local_photo_path + team.getTeamBadge()  + SMALL_512 + pastAndCurrData.get(i).getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION+ " \0");
					}
				}
				break;
			case "DEFENDER":
				team = null;
				Collections.sort(pastAndCurrData, new KabaddiFunctions.tacklePointComparator());
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Header$HeaderOut$Maxsize$txt_Header*GEOM*TEXT SET " + "TOP DEFENDERS" + " \0");
				for(int i=0; i<3; i++) {
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$select_Highlight*FUNCTION*Omo*vis_con SET 0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$Dehighlight$select_LineNumber*FUNCTION*Omo*vis_con SET 1\0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$txt_Rank*GEOM*TEXT SET " + (i+1) + " \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$txt_Name*GEOM*TEXT SET " 
							+ pastAndCurrData.get(i).getPlayer().getTicker_name() + " \0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$Dehighlight$2Line$txt_Title*GEOM*TEXT SET TACKLE POINTS\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$Dehighlight$2Line$txt_StatValue*GEOM*TEXT SET " 
							+ pastAndCurrData.get(i).getTotalTacklePoints() + "\0");
					
					for(Team tm : kabaddiService.getTeams()) {
						if(Integer.valueOf(tm.getTeamApiId()) == pastAndCurrData.get(i).getTeamId()) {
							team = tm;
							break;
						}
					}
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$Dehighlight$img_Base2*TEXTURE*IMAGE SET " + base_path2 +  team.getTeamBadge() + " \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$Dehighlight$img_Text2*TEXTURE*IMAGE SET " + text_path2 +  team.getTeamBadge() + " \0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$img_Text1*TEXTURE*IMAGE SET " + text_path1 +  "TLogo" + " \0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$ImageGrp$img_Logos*TEXTURE*IMAGE SET " + logo_path +  team.getTeamBadge() + " \0");
					
					if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$ImageGrp$img_Player*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() 
								+ SMALL_512 + pastAndCurrData.get(i).getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
					} else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LeaderBoard$Main$PlayerStat$Player_Grp$" + (i+1) + "$ImageGrp$img_Player*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() 
								+ local_photo_path + team.getTeamBadge()  + SMALL_512 + pastAndCurrData.get(i).getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION+ " \0");
					}
				}
				break;
			}
		}
	}
	public void populatePointsTable(PrintWriter print_writer, String viz_scene, String which_type, List<LeagueTeam> pointsTable, Match match, KabaddiService kabaddiService,int whichSide) {
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			String cont = "";
			int omo = 0;
			int row = 1;
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + whichSide + "$select_GraphicsType"
					+ "*FUNCTION*Omo*vis_con SET 6\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side" + whichSide + "$Select_Bottom"
					+ "*FUNCTION*Omo*vis_con SET 3\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$LeftSide$Side" + whichSide + "$Select_LeftSide"
					+ "*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$RightSide$Side" + whichSide + "$Select_RightSide"
					+ "*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Back_All$Main_Base_grp$Select_TLogo"
					+ "*FUNCTION*Omo*vis_con SET 1\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side" + whichSide + "$Option4$txt_Info*GEOM*TEXT "
					+ "SET LEAGUE STANDINGS\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side" + whichSide + "$Option4$txt_Info02*GEOM*TEXT "
					+ "SET " + match.getTournament() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + whichSide + "$PointsTable"
					+ "$Line1$StatValueGrp$Txt_StatValue1*GEOM*TEXT SET P\0");
			
			for(LeagueTeam table : pointsTable) {
				row++;
				
				if(which_type.equalsIgnoreCase("Highlight")) {
					if(table.getTeamName().equalsIgnoreCase(match.getHomeTeam().getTeamBadge()) || 
							table.getTeamName().equalsIgnoreCase(match.getAwayTeam().getTeamBadge())){
						cont = "$Highlight";
						omo = 0;
					}else {
						cont = "$DeHighlight";
						omo = 1;
					}
				}
				else if(which_type.equalsIgnoreCase("dehighlight")) {
					cont = "$DeHighlight";
					omo = 1;
				}
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + whichSide + "$PointsTable"
						+ "$Line" + row + "$Select_High_De*FUNCTION*Omo*vis_con SET " + omo + "\0");
				
				if(table.getQualifiedStatus().trim().equalsIgnoreCase("Q")) {
					print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + whichSide + "$PointsTable"
							+ "$Line" + row + cont + "$Qualify$Select_Qualify*FUNCTION*Omo*vis_con SET 1\0");
				}else {
					print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + whichSide + "$PointsTable"
							+ "$Line" + row + cont + "$Qualify$Select_Qualify*FUNCTION*Omo*vis_con SET 0\0");
				}
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + whichSide + "$PointsTable"
						+ "$Line" + row + cont + "$StatHeadGrp$Txt_No*GEOM*TEXT SET " + (row-1) + "\0");
				
				for(Team tm : kabaddiService.getTeams()) {
					if(tm.getTeamBadge().equalsIgnoreCase(table.getTeamName())) {
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + whichSide + "$PointsTable$"
								+ "Line" + row + cont + "$StatHeadGrp$Txt_StatHead*GEOM*TEXT SET " + tm.getTeamName4() + "\0");
						
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + whichSide + "$PointsTable"
								+ "$Line" + row + cont + "$StatHeadGrp$Img_Base01*TEXTURE*IMAGE SET " + base_path1 + tm.getTeamBadge() + "\0");
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + whichSide + "$PointsTable"
								+ "$Line" + row + cont + "$StatHeadGrp$Img_Text01*TEXTURE*IMAGE SET " + text_path1 + tm.getTeamBadge() + "\0");
						
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + whichSide + "$PointsTable"
								+ "$Line" + row + cont + "$StatValueGrp$Img_Base02*TEXTURE*IMAGE SET " + base_path2 + tm.getTeamBadge() + "\0");
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + whichSide + "$PointsTable"
								+ "$Line" + row + cont + "$StatValueGrp$Img_Text02*TEXTURE*IMAGE SET " + text_path2 + tm.getTeamBadge() + "\0");
					}
				}
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + whichSide + "$PointsTable$Line"+row+ cont +"$StatValueGrp$Txt_StatValue1*GEOM*TEXT SET " + 
						table.getPlayed() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + whichSide + "$PointsTable$Line"+row+ cont +"$StatValueGrp$Txt_StatValue2*GEOM*TEXT SET " + 
						table.getWon() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + whichSide + "$PointsTable$Line"+row+ cont +"$StatValueGrp$Txt_StatValue3*GEOM*TEXT SET " + 
						table.getLost() + "\0");
//				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side0" + whichSide + "$Standings$DataAll$Details$"+row+"$Txt05*GEOM*TEXT SET " + 
//						table.getDrawn() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + whichSide + "$PointsTable$Line"+row+ cont +"$StatValueGrp$Txt_StatValue4*GEOM*TEXT SET " + 
						table.getGD() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + whichSide + "$PointsTable$Line"+row+ cont +"$StatValueGrp$Txt_StatValue5*GEOM*TEXT SET " + 
						table.getPoints() + "\0");
			}
		}
	}
//	public void populateTodayTopPerformer(PrintWriter print_writer,String viz_scene, String whichType, Match match, KabaddiService kabaddiService, Configurations config) throws StreamReadException, DatabindException, IOException {
//		if (match == null) {
//			this.status = "ERROR: Match is null";
//		}else {
//			Team team =null;
//			String selectplayer = "";	
//			PlayerInfo playerInfo = new PlayerInfo();
//			playerInfo = new ObjectMapper().readValue(new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.SOURCE_DIRECTORY + "playerinfo" + 
//					KabaddiUtil.JSON_EXTENSION), PlayerInfo.class);
//			
////			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
////					+ "*FUNCTION*Omo*vis_con SET 3\0");
//			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Select_Bottom"
//					+ "*FUNCTION*Omo*vis_con SET 3\0");
//			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$LeftSide$Side1$Select_LeftSide"
//					+ "*FUNCTION*Omo*vis_con SET 0\0");
//			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$RightSide$Side1$Select_RightSide"
//					+ "*FUNCTION*Omo*vis_con SET 0\0");
//			
//			print_writer.println("-1 RENDERER*TREE*$Main$Back_All$Main_Base_grp$Select_TLogo"
//					+ "*FUNCTION*Omo*vis_con SET 1\0");
//			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Select_Bottom$Option4$txt_Info02"
//					+ "*GEOM*TEXT SET TODAY\0");
//			
//			switch (which_gfx.toUpperCase()) {
//			case "TOP_3":
//				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
//						+ "*FUNCTION*Omo*vis_con SET 3\0");
//				break;
//
//			case "TOP_5":
//				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
//						+ "*FUNCTION*Omo*vis_con SET 10\0");
//				break;
//			}
//			
//			switch(whichType.toUpperCase()) {
//			case "RAIDER":
//				
//				print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Select_Bottom$Option4$txt_Info"
//						+ "*GEOM*TEXT SET TOP RAIDERS\0");
//				
//				switch (which_gfx.toUpperCase()) {
//				case "TOP_3":
//					for(int i=0; i<3; i++) {
//						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
//								+ "$Txt_StatHead1*GEOM*TEXT SET " + "PTS" + "\0");
//						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
//								+ "$Txt_StatHead2*GEOM*TEXT SET " + "S/R" + "\0");
//						
//						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Header$txt_Text01"
//								+ "*GEOM*TEXT SET " + (i+1) + "\0");
//						
//						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
//								+ "$Txt_StatValue1*GEOM*TEXT SET " + playerInfo.getRaiderStat().get(i).getRaidPoints() + "\0");
//						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
//								+ "$Txt_StatValue3*GEOM*TEXT SET " + playerInfo.getRaiderStat().get(i).getRaidSR() + "\0");
//						
//						for(Player plyr : kabaddiService.getAllPlayer()) {
//							if(Integer.parseInt(plyr.getPlayerAPIId()) == playerInfo.getRaiderStat().get(i).getRaiderId()) {
//								if(plyr.getSurname() != null) {
//									print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Header$Img_Text02"
//											+ "*GEOM*TEXT SET " + plyr.getFirstname() + "\0");
//									print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Header$txt_Name"
//											+ "*GEOM*TEXT SET " + plyr.getSurname() + "\0");
//								}else {
//									print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Header$Img_Text02"
//											+ "*GEOM*TEXT SET \0");
//									print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Header$txt_Name"
//											+ "*GEOM*TEXT SET " + plyr.getFirstname() + "\0");
//								}
//								for(Team tm : kabaddiService.getTeams()) {
//									if(tm.getTeamId() == plyr.getTeamId()) {
//										team = tm;
//										break;
//									}
//								}
//								if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
//									print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$Player_Grp$Img_Player"
//											+ "*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() + CENTRE_512 + 
//											plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION  + "\0");
//								} else {
//									print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$Player_Grp$Img_Player"
//											+ "*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge()  
//											+ CENTRE_512 + plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION  + "\0");
//								}
//								
//								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$Player_Grp$Img_Logo"
//										+ "*TEXTURE*IMAGE SET " + logo_path + team.getTeamBadge() + "\0");
//								
//								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "Data_All$Player_Grp"
//										+ "$Img_Base01*TEXTURE*IMAGE SET " + base_path1 + team.getTeamBadge() + "\0");
//								
//								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "Data_All$StatValueGrp"
//										+ "$Img_Base02*TEXTURE*IMAGE SET " + base_path2 + team.getTeamBadge() + "\0");
//								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "Data_All$StatValueGrp"
//										+ "$Img_Text02*TEXTURE*IMAGE SET " + text_path2 + team.getTeamBadge() + "\0");
//								
//								break;
//							}
//						}
//					}
//					break;
//				case "TOP_5":
//					for(int j =1; j<=2; j++) {
//						
//						if(j==1) {
//							selectplayer = "$Highlight";
//						}else if(j==2) {
//							selectplayer = "$DeHighlight";
//						}
//						
//						for(int i=0; i<5; i++) {
//							
//							for(Player plyr : kabaddiService.getAllPlayer()) {
//								if(Integer.parseInt(plyr.getPlayerAPIId()) == playerInfo.getRaiderStat().get(i).getRaiderId()) {
//									
//									print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer + "$Txt_Name"
//											+ "*GEOM*TEXT SET " + plyr.getFull_name() + "\0");
//									
//									for(Team tm : kabaddiService.getTeams()) {
//										if(tm.getTeamId() == plyr.getTeamId()) {
//											team = tm;
//											break;
//										}
//									}
//									print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer + "$Txt_TeamName"
//											+ "*GEOM*TEXT SET " + team.getTeamName1() + "\0");
//									
//									if(selectplayer.equalsIgnoreCase("$Highlight")) {
//										if(i==0) {
//											print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$RightDataAll$Player_All"
//													+ "$Img_Base01*TEXTURE*IMAGE SET " + base_path1 + team.getTeamBadge() + "\0");
//											print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$RightDataAll$Player_All"
//													+ "$Img_Base02*TEXTURE*IMAGE SET " + base_path2 + team.getTeamBadge() + "\0");
//											
//											if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
//												print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$RightDataAll$Img_Player"
//														+ "*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() + CENTRE_512 + 
//														plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION  + "\0");
//											} else {
//												if (!new File("\\\\" + config.getIpAddress() + "\\c\\Images\\KCL\\Photos\\" + team.getTeamBadge() + CENTRE_512 + plyr.getPhoto() + 
//														KabaddiUtil.PNG_EXTENSION).exists()) {
//													
//												}
//												print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$RightDataAll$Img_Player"
//														+ "*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge()  + CENTRE_512 + 
//														plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION  + "\0");
//											}
//										}
//										
//										print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer
//												+ "$Img_Base01*TEXTURE*IMAGE SET " + base_path1 + team.getTeamBadge() + "\0");
//										print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer
//												+ "$Img_Text01*TEXTURE*IMAGE SET " + text_path1 + team.getTeamBadge() + "\0");
//										
//										print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer
//												+ "$Img_Base02*TEXTURE*IMAGE SET " + base_path2 + team.getTeamBadge() + "\0");
//										print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer
//												+ "$Img_Text02*TEXTURE*IMAGE SET " + text_path2 + team.getTeamBadge() + "\0");
//									}
//									
//									print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer + "$Txt_StatValue"
//											+ "*GEOM*TEXT SET " + playerInfo.getRaiderStat().get(i).getRaidPoints() + "\0");
//									break;
//								}
//							}
//						}
//					}
//					break;	
//				}
//				
//				break;
//			case "DEFENDER":
//				
//				print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Select_Bottom$Option4$txt_Info"
//						+ "*GEOM*TEXT SET TOP DEFENDERS\0");
//				
//				switch (which_gfx.toUpperCase()) {
//				case "TOP_3":
//					for(int i=0; i<3; i++) {
//						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
//								+ "$Txt_StatHead1*GEOM*TEXT SET " + "PTS" + "\0");
//						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
//								+ "$Txt_StatHead2*GEOM*TEXT SET " + "S/R" + "\0");
//						
//						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Header$txt_Text01"
//								+ "*GEOM*TEXT SET " + (i+1) + "\0");
//						
//						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
//								+ "$Txt_StatValue1*GEOM*TEXT SET " + playerInfo.getDefenderStat().get(i).getTacklePoints() + "\0");
//						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
//								+ "$Txt_StatValue3*GEOM*TEXT SET " + playerInfo.getDefenderStat().get(i).getTackleSR() + "\0");
//						
//						for(Player plyr : kabaddiService.getAllPlayer()) {
//							if(Integer.parseInt(plyr.getPlayerAPIId()) == playerInfo.getDefenderStat().get(i).getDefenderId()) {
//								if(plyr.getSurname() != null) {
//									print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Header$Img_Text02"
//											+ "*GEOM*TEXT SET " + plyr.getFirstname() + "\0");
//									print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Header$txt_Name"
//											+ "*GEOM*TEXT SET " + plyr.getSurname() + "\0");
//								}else {
//									print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Header$Img_Text02"
//											+ "*GEOM*TEXT SET \0");
//									print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Header$txt_Name"
//											+ "*GEOM*TEXT SET " + plyr.getFirstname() + "\0");
//								}
//								for(Team tm : kabaddiService.getTeams()) {
//									if(tm.getTeamId() == plyr.getTeamId()) {
//										team = tm;
//										break;
//									}
//								}
//								if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
//									print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$Player_Grp$Img_Player"
//											+ "*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() + CENTRE_512 + 
//											plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION  + "\0");
//								} else {
//									print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$Player_Grp$Img_Player"
//											+ "*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge()  + 
//											CENTRE_512 + plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION  + "\0");
//								}
//								
//								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$Player_Grp$Img_Logo"
//										+ "*TEXTURE*IMAGE SET " + logo_path + team.getTeamBadge() + "\0");
//								
//								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "Data_All$Player_Grp"
//										+ "$Img_Base01*TEXTURE*IMAGE SET " + base_path1 + team.getTeamBadge() + "\0");
//								
//								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "Data_All$StatValueGrp"
//										+ "$Img_Base02*TEXTURE*IMAGE SET " + base_path2 + team.getTeamBadge() + "\0");
//								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "Data_All$StatValueGrp"
//										+ "$Img_Text02*TEXTURE*IMAGE SET " + text_path2 + team.getTeamBadge() + "\0");
//								break;
//							}
//						}
//					}
//					break;
//
//				case "TOP_5":
//					for(int j =1; j<=2; j++) {
//						
//						if(j==1) {
//							selectplayer = "$Highlight";
//						}else if(j==2) {
//							selectplayer = "$DeHighlight";
//						}
//						
//						for(int i=0; i<5; i++) {
//							
//							for(Player plyr : kabaddiService.getAllPlayer()) {
//								if(Integer.parseInt(plyr.getPlayerAPIId()) == playerInfo.getDefenderStat().get(i).getDefenderId()) {
//									
//									print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer + "$Txt_Name"
//											+ "*GEOM*TEXT SET " + plyr.getFull_name() + "\0");
//									
//									for(Team tm : kabaddiService.getTeams()) {
//										if(tm.getTeamId() == plyr.getTeamId()) {
//											team = tm;
//											break;
//										}
//									}
//									print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer + "$Txt_TeamName"
//											+ "*GEOM*TEXT SET " + team.getTeamName1() + "\0");
//									
//									if(selectplayer.equalsIgnoreCase("$Highlight")) {
//										if(i==0) {
//											print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$RightDataAll$Player_All"
//													+ "$Img_Base01*TEXTURE*IMAGE SET " + base_path1 + team.getTeamBadge() + "\0");
//											print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$RightDataAll$Player_All"
//													+ "$Img_Base02*TEXTURE*IMAGE SET " + base_path2 + team.getTeamBadge() + "\0");
//											
//											if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
//												print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$RightDataAll$Img_Player"
//														+ "*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() + CENTRE_512 + 
//														plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION  + "\0");
//											} else {
//												if (!new File("\\\\" + config.getIpAddress() + "\\c\\Images\\KCL\\Photos\\" + team.getTeamBadge() + CENTRE_512 + plyr.getPhoto() + 
//														KabaddiUtil.PNG_EXTENSION).exists()) {
//													
//												}
//												print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$RightDataAll$Img_Player"
//														+ "*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge()  + CENTRE_512 + 
//														plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION  + "\0");
//											}
//										}
//										
//										print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer
//												+ "$Img_Base01*TEXTURE*IMAGE SET " + base_path1 + team.getTeamBadge() + "\0");
//										print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer
//												+ "$Img_Text01*TEXTURE*IMAGE SET " + text_path1 + team.getTeamBadge() + "\0");
//										
//										print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer
//												+ "$Img_Base02*TEXTURE*IMAGE SET " + base_path2 + team.getTeamBadge() + "\0");
//										print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer
//												+ "$Img_Text02*TEXTURE*IMAGE SET " + text_path2 + team.getTeamBadge() + "\0");
//									}
//									
//									print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer + "$Txt_StatValue"
//											+ "*GEOM*TEXT SET " + playerInfo.getDefenderStat().get(i).getTacklePoints() + "\0");
//									break;
//								}
//							}
//						}
//					}
//					break;
//				}
//				break;
//			}
//		}
//	}
	
	@SuppressWarnings("unused")
	public void populateTodayTopPerformer(PrintWriter print_writer,String viz_scene, String whichType, Match match, KabaddiService kabaddiService, Configurations config) throws StreamReadException, DatabindException, IOException {
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			int row = 0;
			String selectplayer = "";
			List<PlayerPreMatchData> playerInMatchDataList =  KabaddiFunctions.getInMatchPlayerData(match, kabaddiService);
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Select_Bottom"
					+ "*FUNCTION*Omo*vis_con SET 3\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$LeftSide$Side1$Select_LeftSide"
					+ "*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$RightSide$Side1$Select_RightSide"
					+ "*FUNCTION*Omo*vis_con SET 0\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Back_All$Main_Base_grp$Select_TLogo"
					+ "*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Select_Bottom$Option4$txt_Info02"
					+ "*GEOM*TEXT SET THIS MATCH\0");
			
			switch (which_gfx.toUpperCase()) {
			case "TOP_3":
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
						+ "*FUNCTION*Omo*vis_con SET 3\0");
				break;

			case "TOP_5":
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
						+ "*FUNCTION*Omo*vis_con SET 10\0");
				break;
			}
			
			Team team = null;
			
			switch(whichType.toUpperCase()) {
			case "RAIDER":
				print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Select_Bottom$Option4$txt_Info"
						+ "*GEOM*TEXT SET TOP RAIDERS\0");
				Collections.sort(playerInMatchDataList, new KabaddiFunctions.raidPointComparator());
				
				switch (which_gfx.toUpperCase()) {
				case "TOP_3":
					
					for(int i=0; i<3; i++) {
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
								+ "$Txt_StatHead1*GEOM*TEXT SET " + "RAID PTS" + "\0");
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
								+ "$Txt_StatHead2*GEOM*TEXT SET " + "RAID S/R" + "\0");
						
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Header$txt_Text01"
								+ "*GEOM*TEXT SET " + (i+1) + "\0");
						
//						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + 
//								"$Txt06*GEOM*TEXT SET HIGH 5s\0");
//						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$Select"
//								+ "*FUNCTION*Omo*vis_con SET 1\0");
						
						if(playerInMatchDataList.get(i).getPlayer().getSurname() != null) {
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Header$Img_Text02"
									+ "*GEOM*TEXT SET " + playerInMatchDataList.get(i).getPlayer().getFirstname() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Header$txt_Name"
									+ "*GEOM*TEXT SET " + playerInMatchDataList.get(i).getPlayer().getSurname() + "\0");
						}else {
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Header$Img_Text02"
									+ "*GEOM*TEXT SET \0");
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Header$txt_Name"
									+ "*GEOM*TEXT SET " + playerInMatchDataList.get(i).getPlayer().getFirstname() + "\0");
						}
						for(Team tm : kabaddiService.getTeams()) {
							if(Integer.valueOf(tm.getTeamApiId()) == playerInMatchDataList.get(i).getTeamId()) {
								team = tm;
								break;
							}
						}
						if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$Player_Grp$Img_Player"
									+ "*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() + CENTRE_512 + 
									playerInMatchDataList.get(i).getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION  + "\0");
						} else {
							if (!new File("\\\\" + config.getIpAddress() + "\\c\\Images\\KCL\\Photos\\" + team.getTeamBadge() + CENTRE_512 + 
									playerInMatchDataList.get(i).getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION).exists()) {
								
							}
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$Player_Grp$Img_Player"
									+ "*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge()  + CENTRE_512 + 
									playerInMatchDataList.get(i).getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION  + "\0");
						}
						
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$Player_Grp$Img_Logo"
								+ "*TEXTURE*IMAGE SET " + logo_path + team.getTeamBadge() + "\0");
						
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$Player_Grp"
								+ "$Img_Base01*TEXTURE*IMAGE SET " + base_path1 + team.getTeamBadge() + "\0");
						
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
								+ "$Img_Base02*TEXTURE*IMAGE SET " + base_path2 + team.getTeamBadge() + "\0");
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
								+ "$Img_Text02*TEXTURE*IMAGE SET " + text_path2 + team.getTeamBadge() + "\0");
						
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
								+ "$Txt_StatValue1*GEOM*TEXT SET " + playerInMatchDataList.get(i).getTotalRaidPoints() + "\0");
						
//						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + 
//								"$3Data$Txt07*GEOM*TEXT SET " + pastAndCurrData.get(i).getHighFive() + "\0");
						
						if(playerInMatchDataList.get(i).getTotalRaids() > 0) {
							double sr_val = (((double)playerInMatchDataList.get(i).getTotalRaidPoints() / (double)playerInMatchDataList.get(i).getTotalRaids()) * 100);
							
							if(sr_val > 0) {
								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
										+ "$Txt_StatValue3*GEOM*TEXT SET " + (int)sr_val + "\0");
							}else {
								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
										+ "$Txt_StatValue3*GEOM*TEXT SET -\0");
							}
						}else {
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
									+ "$Txt_StatValue3*GEOM*TEXT SET -\0");
						}
					}
					break;

				case "TOP_5":
					for(int j =1; j<=2; j++) {
						
						if(j==1) {
							selectplayer = "$Highlight";
						}else if(j==2) {
							selectplayer = "$DeHighlight";
						}
						
						for(int i=0; i<5; i++) {
							
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer + "$Txt_Name"
									+ "*GEOM*TEXT SET " + playerInMatchDataList.get(i).getPlayer().getFull_name() + "\0");
							
							for(Team tm : kabaddiService.getTeams()) {
								if(Integer.valueOf(tm.getTeamApiId()) == playerInMatchDataList.get(i).getTeamId()) {
									team = tm;
									break;
								}
							}
							
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer + "$Txt_TeamName"
									+ "*GEOM*TEXT SET " + team.getTeamName1() + "\0");
							
							if(selectplayer.equalsIgnoreCase("$Highlight")) {
								if(i==0) {
									print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$RightDataAll$Player_All"
											+ "$Img_Base01*TEXTURE*IMAGE SET " + base_path1 + team.getTeamBadge() + "\0");
									print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$RightDataAll$Player_All"
											+ "$Img_Base02*TEXTURE*IMAGE SET " + base_path2 + team.getTeamBadge() + "\0");
									
									if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
										print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$RightDataAll$Img_Player"
												+ "*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() + CENTRE_512 + 
												playerInMatchDataList.get(i).getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION  + "\0");
									} else {
										if (!new File("\\\\" + config.getIpAddress() + "\\c\\Images\\KCL\\Photos\\" + team.getTeamBadge() + CENTRE_512 + playerInMatchDataList.get(i).getPlayer().getPhoto() + 
												KabaddiUtil.PNG_EXTENSION).exists()) {
											
										}
										print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$RightDataAll$Img_Player"
												+ "*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge()  + CENTRE_512 + 
												playerInMatchDataList.get(i).getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION  + "\0");
									}
								}
								
								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer
										+ "$Img_Base01*TEXTURE*IMAGE SET " + base_path1 + team.getTeamBadge() + "\0");
								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer
										+ "$Img_Text01*TEXTURE*IMAGE SET " + text_path1 + team.getTeamBadge() + "\0");
								
								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer
										+ "$Img_Base02*TEXTURE*IMAGE SET " + base_path2 + team.getTeamBadge() + "\0");
								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer
										+ "$Img_Text02*TEXTURE*IMAGE SET " + text_path2 + team.getTeamBadge() + "\0");
							}
							
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer + "$Txt_StatValue"
									+ "*GEOM*TEXT SET " + playerInMatchDataList.get(i).getTotalRaidPoints() + "\0");
						}
					}
					
					break;
				}
				
				break;
			case "DEFENDER":
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Select_Bottom$Option4$txt_Info"
						+ "*GEOM*TEXT SET TOP DEFENDERS\0");
				Collections.sort(playerInMatchDataList, new KabaddiFunctions.tacklePointComparator());
				
				switch (which_gfx.toUpperCase()) {
				case "TOP_3":
					for(int i=0; i<3; i++) {
//						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + 
//								"$Txt06*GEOM*TEXT SET HIGH 5s\0");
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
								+ "$Txt_StatHead1*GEOM*TEXT SET " + "TACKLE PTS" + "\0");
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
								+ "$Txt_StatHead2*GEOM*TEXT SET " + "TACKLE S/R" + "\0");
						
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Header$txt_Text01"
								+ "*GEOM*TEXT SET " + (i+1) + "\0");
						
						
						if(playerInMatchDataList.get(i).getPlayer().getSurname() != null) {
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Header$Img_Text02"
									+ "*GEOM*TEXT SET " + playerInMatchDataList.get(i).getPlayer().getFirstname() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Header$txt_Name"
									+ "*GEOM*TEXT SET " + playerInMatchDataList.get(i).getPlayer().getSurname() + "\0");
						}else {
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Header$Img_Text02"
									+ "*GEOM*TEXT SET \0");
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Header$txt_Name"
									+ "*GEOM*TEXT SET " + playerInMatchDataList.get(i).getPlayer().getFirstname() + "\0");
						}
						for(Team tm : kabaddiService.getTeams()) {
							if(Integer.valueOf(tm.getTeamApiId()) == playerInMatchDataList.get(i).getTeamId()) {
								team = tm;
								break;
							}
						}
						if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$Player_Grp$Img_Player"
									+ "*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() + CENTRE_512 + 
									playerInMatchDataList.get(i).getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION  + "\0");
						} else {
							if (!new File("\\\\" + config.getIpAddress() + "\\c\\Images\\KCL\\Photos\\" + team.getTeamBadge() + CENTRE_512 + playerInMatchDataList.get(i).getPlayer().getPhoto() + 
									KabaddiUtil.PNG_EXTENSION).exists()) {
								
							}
							
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$Player_Grp$Img_Player"
									+ "*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge()  + CENTRE_512 + 
									playerInMatchDataList.get(i).getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION  + "\0");
						}
						
						
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$Player_Grp$Img_Logo"
								+ "*TEXTURE*IMAGE SET " + logo_path + team.getTeamBadge() + "\0");
						
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$Player_Grp"
								+ "$Img_Base01*TEXTURE*IMAGE SET " + base_path1 + team.getTeamBadge() + "\0");
						
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
								+ "$Img_Base02*TEXTURE*IMAGE SET " + base_path2 + team.getTeamBadge() + "\0");
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
								+ "$Img_Text02*TEXTURE*IMAGE SET " + text_path2 + team.getTeamBadge() + "\0");
						
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
								+ "$Txt_StatValue1*GEOM*TEXT SET " + playerInMatchDataList.get(i).getTotalTacklePoints() + "\0");
						
						if(playerInMatchDataList.get(i).getTotalTackles() > 0) {
							double sr_val = (((double)playerInMatchDataList.get(i).getTotalTacklePoints() / (double)playerInMatchDataList.get(i).getTotalTackles()) * 100);
							
							if(sr_val > 0) {
								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
										+ "$Txt_StatValue3*GEOM*TEXT SET " + (int)sr_val + "\0");
							}else {
								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
										+ "$Txt_StatValue3*GEOM*TEXT SET -\0");
							}
						}else {
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
									+ "$Txt_StatValue3*GEOM*TEXT SET -\0");
						}
					}
					break;

				case "TOP_5":
					for(int j =1; j<=2; j++) {
						
						if(j==1) {
							selectplayer = "$Highlight";
						}else if(j==2) {
							selectplayer = "$DeHighlight";
						}
						
						for(int i=0; i<5; i++) {

							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer + "$Txt_Name"
									+ "*GEOM*TEXT SET " + playerInMatchDataList.get(i).getPlayer().getFull_name() + "\0");
							
							for(Team tm : kabaddiService.getTeams()) {
								if(Integer.valueOf(tm.getTeamApiId()) == playerInMatchDataList.get(i).getTeamId()) {
									team = tm;
									break;
								}
							}
							
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer + "$Txt_TeamName"
									+ "*GEOM*TEXT SET " + team.getTeamName1() + "\0");
							
							if(selectplayer.equalsIgnoreCase("$Highlight")) {
								if(i==0) {
									print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$RightDataAll$Player_All"
											+ "$Img_Base01*TEXTURE*IMAGE SET " + base_path1 + team.getTeamBadge() + "\0");
									print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$RightDataAll$Player_All"
											+ "$Img_Base02*TEXTURE*IMAGE SET " + base_path2 + team.getTeamBadge() + "\0");
									
									if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
										print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$RightDataAll$Img_Player"
												+ "*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() + CENTRE_512 + 
												playerInMatchDataList.get(i).getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION  + "\0");
									} else {
										if (!new File("\\\\" + config.getIpAddress() + "\\c\\Images\\KCL\\Photos\\" + team.getTeamBadge() + CENTRE_512 + playerInMatchDataList.get(i).getPlayer().getPhoto() + 
												KabaddiUtil.PNG_EXTENSION).exists()) {
											
										}
										print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$RightDataAll$Img_Player"
												+ "*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge()  + CENTRE_512 + 
												playerInMatchDataList.get(i).getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION  + "\0");
									}
								}
								
								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer
										+ "$Img_Base01*TEXTURE*IMAGE SET " + base_path1 + team.getTeamBadge() + "\0");
								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer
										+ "$Img_Text01*TEXTURE*IMAGE SET " + text_path1 + team.getTeamBadge() + "\0");
								
								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer
										+ "$Img_Base02*TEXTURE*IMAGE SET " + base_path2 + team.getTeamBadge() + "\0");
								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer
										+ "$Img_Text02*TEXTURE*IMAGE SET " + text_path2 + team.getTeamBadge() + "\0");
							}
							
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer + "$Txt_StatValue"
									+ "*GEOM*TEXT SET " + playerInMatchDataList.get(i).getTotalTacklePoints() + "\0");
						}
					}
					break;
				}
				
				break;	
			}
		}
	}
	public void populateLeaderBoard(PrintWriter print_writer,List<PlayerPreMatchData> playerPreMatchData,String viz_scene, String whichType,String showData, Match match, KabaddiService kabaddiService, Configurations config) throws InterruptedException {
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			int row = 0;
			String selectplayer = "";
			List<PlayerPreMatchData> pastAndCurrData = new ArrayList<PlayerPreMatchData>();
			//List<PlayerPreMatchData> playerPreMatchDataList =  KabaddiFunctions.getPlayerPreMatchData(match, kabaddiService);
			if(showData.equalsIgnoreCase("WITHOUT_CUR")) {
				pastAndCurrData = playerPreMatchData;
				
			}else if(showData.equalsIgnoreCase("WITH_CUR")) {
				pastAndCurrData = KabaddiFunctions.getPastAndCurrentMatchData(playerPreMatchData, match, kabaddiService);
				
			}
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Select_Bottom"
					+ "*FUNCTION*Omo*vis_con SET 3\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$LeftSide$Side1$Select_LeftSide"
					+ "*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$RightSide$Side1$Select_RightSide"
					+ "*FUNCTION*Omo*vis_con SET 0\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Back_All$Main_Base_grp$Select_TLogo"
					+ "*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Select_Bottom$Option4$txt_Info02"
					+ "*GEOM*TEXT SET " + match.getTournament() + "\0");
			
			switch (which_gfx.toUpperCase()) {
			case "TOP_3":
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
						+ "*FUNCTION*Omo*vis_con SET 3\0");
				break;

			case "TOP_5":
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
						+ "*FUNCTION*Omo*vis_con SET 10\0");
				break;
			}
			
			Team team = null;
			
			switch(whichType.toUpperCase()) {
			case "RAIDER":
				print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Select_Bottom$Option4$txt_Info"
						+ "*GEOM*TEXT SET TOP RAIDERS\0");
				Collections.sort(pastAndCurrData, new KabaddiFunctions.raidPointComparator());
				
				switch (which_gfx.toUpperCase()) {
				case "TOP_3":
					
					for(int i=0; i<3; i++) {
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
								+ "$Txt_StatHead1*GEOM*TEXT SET " + "RAID PTS" + "\0");
//						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
//								+ "$Txt_StatHead2*GEOM*TEXT SET " + "RAID S/R" + "\0");
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
								+ "$Txt_StatHead2*GEOM*TEXT SET " + "SUPER 10s" + "\0");
						
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Header$txt_Text01"
								+ "*GEOM*TEXT SET " + (i+1) + "\0");
						
//						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + 
//								"$Txt06*GEOM*TEXT SET HIGH 5s\0");
//						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + "$Select"
//								+ "*FUNCTION*Omo*vis_con SET 1\0");
						
						if(pastAndCurrData.get(i).getPlayer().getSurname() != null) {
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Header$Img_Text02"
									+ "*GEOM*TEXT SET " + pastAndCurrData.get(i).getPlayer().getFirstname() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Header$txt_Name"
									+ "*GEOM*TEXT SET " + pastAndCurrData.get(i).getPlayer().getSurname() + "\0");
						}else {
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Header$Img_Text02"
									+ "*GEOM*TEXT SET \0");
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Header$txt_Name"
									+ "*GEOM*TEXT SET " + pastAndCurrData.get(i).getPlayer().getFirstname() + "\0");
						}
						for(Team tm : kabaddiService.getTeams()) {
							if(Integer.valueOf(tm.getTeamApiId()) == pastAndCurrData.get(i).getTeamId()) {
								team = tm;
								break;
							}
						}
						if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$Player_Grp$Img_Player"
									+ "*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() + CENTRE_512 + 
									pastAndCurrData.get(i).getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION  + "\0");
						} else {
							if (!new File("\\\\" + config.getIpAddress() + "\\c\\Images\\KCL\\Photos\\" + team.getTeamBadge() + CENTRE_512 + 
									pastAndCurrData.get(i).getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION).exists()) {
								
							}
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$Player_Grp$Img_Player"
									+ "*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge()  + CENTRE_512 + 
									pastAndCurrData.get(i).getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION  + "\0");
						}
						
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$Player_Grp$Img_Logo"
								+ "*TEXTURE*IMAGE SET " + logo_path + team.getTeamBadge() + "\0");
						
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$Player_Grp"
								+ "$Img_Base01*TEXTURE*IMAGE SET " + base_path1 + team.getTeamBadge() + "\0");
						
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
								+ "$Img_Base02*TEXTURE*IMAGE SET " + base_path2 + team.getTeamBadge() + "\0");
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
								+ "$Img_Text02*TEXTURE*IMAGE SET " + text_path2 + team.getTeamBadge() + "\0");
						
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
								+ "$Txt_StatValue1*GEOM*TEXT SET " + pastAndCurrData.get(i).getTotalRaidPoints() + "\0");
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
								+ "$Txt_StatValue3*GEOM*TEXT SET " + pastAndCurrData.get(i).getSuperTen() + "\0");
						
//						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + 
//								"$3Data$Txt07*GEOM*TEXT SET " + pastAndCurrData.get(i).getHighFive() + "\0");
						
//						if(pastAndCurrData.get(i).getTotalRaids() > 0) {
//							double sr_val = (((double)pastAndCurrData.get(i).getTotalRaidPoints() / (double)pastAndCurrData.get(i).getTotalRaids()) * 100);
//							
//							if(sr_val > 0) {
//								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
//										+ "$Txt_StatValue3*GEOM*TEXT SET " + (int)sr_val + "\0");
//							}else {
//								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
//										+ "$Txt_StatValue3*GEOM*TEXT SET -\0");
//							}
//						}else {
//							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
//									+ "$Txt_StatValue3*GEOM*TEXT SET -\0");
//						}
					}
					break;

				case "TOP_5":
					for(int j =1; j<=2; j++) {
						
						if(j==1) {
							selectplayer = "$Highlight";
						}else if(j==2) {
							selectplayer = "$DeHighlight";
						}
						
						for(int i=0; i<5; i++) {
							
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer + "$Txt_Name"
									+ "*GEOM*TEXT SET " + pastAndCurrData.get(i).getPlayer().getFull_name() + "\0");
							
							for(Team tm : kabaddiService.getTeams()) {
								if(Integer.valueOf(tm.getTeamApiId()) == pastAndCurrData.get(i).getTeamId()) {
									team = tm;
									break;
								}
							}
							
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer + "$Txt_TeamName"
									+ "*GEOM*TEXT SET " + team.getTeamName1() + "\0");
							
							if(selectplayer.equalsIgnoreCase("$Highlight")) {
								if(i==0) {
									print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$RightDataAll$Player_All"
											+ "$Img_Base01*TEXTURE*IMAGE SET " + base_path1 + team.getTeamBadge() + "\0");
									print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$RightDataAll$Player_All"
											+ "$Img_Base02*TEXTURE*IMAGE SET " + base_path2 + team.getTeamBadge() + "\0");
									
									if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
										print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$RightDataAll$Img_Player"
												+ "*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() + CENTRE_512 + 
												pastAndCurrData.get(i).getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION  + "\0");
									} else {
										if (!new File("\\\\" + config.getIpAddress() + "\\c\\Images\\KCL\\Photos\\" + team.getTeamBadge() + CENTRE_512 + pastAndCurrData.get(i).getPlayer().getPhoto() + 
												KabaddiUtil.PNG_EXTENSION).exists()) {
											
										}
										print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$RightDataAll$Img_Player"
												+ "*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge()  + CENTRE_512 + 
												pastAndCurrData.get(i).getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION  + "\0");
									}
								}
								
								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer
										+ "$Img_Base01*TEXTURE*IMAGE SET " + base_path1 + team.getTeamBadge() + "\0");
								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer
										+ "$Img_Text01*TEXTURE*IMAGE SET " + text_path1 + team.getTeamBadge() + "\0");
								
								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer
										+ "$Img_Base02*TEXTURE*IMAGE SET " + base_path2 + team.getTeamBadge() + "\0");
								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer
										+ "$Img_Text02*TEXTURE*IMAGE SET " + text_path2 + team.getTeamBadge() + "\0");
							}
							
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer + "$Txt_StatValue"
									+ "*GEOM*TEXT SET " + pastAndCurrData.get(i).getTotalRaidPoints() + "\0");
						}
					}
					
					break;
				}
				
				break;
			case "DEFENDER":
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Select_Bottom$Option4$txt_Info"
						+ "*GEOM*TEXT SET TOP DEFENDERS\0");
				Collections.sort(pastAndCurrData, new KabaddiFunctions.tacklePointComparator());
				
				switch (which_gfx.toUpperCase()) {
				case "TOP_3":
					for(int i=0; i<3; i++) {
//						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + (i+1) + 
//								"$Txt06*GEOM*TEXT SET HIGH 5s\0");
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
								+ "$Txt_StatHead1*GEOM*TEXT SET " + "TACKLE PTS" + "\0");
//						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
//								+ "$Txt_StatHead2*GEOM*TEXT SET " + "TACKLE S/R" + "\0");
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
								+ "$Txt_StatHead2*GEOM*TEXT SET " + "HIGH 5s" + "\0");
						
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Header$txt_Text01"
								+ "*GEOM*TEXT SET " + (i+1) + "\0");
						
						
						if(pastAndCurrData.get(i).getPlayer().getSurname() != null) {
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Header$Img_Text02"
									+ "*GEOM*TEXT SET " + pastAndCurrData.get(i).getPlayer().getFirstname() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Header$txt_Name"
									+ "*GEOM*TEXT SET " + pastAndCurrData.get(i).getPlayer().getSurname() + "\0");
						}else {
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Header$Img_Text02"
									+ "*GEOM*TEXT SET \0");
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Header$txt_Name"
									+ "*GEOM*TEXT SET " + pastAndCurrData.get(i).getPlayer().getFirstname() + "\0");
						}
						for(Team tm : kabaddiService.getTeams()) {
							if(Integer.valueOf(tm.getTeamApiId()) == pastAndCurrData.get(i).getTeamId()) {
								team = tm;
								break;
							}
						}
						if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$Player_Grp$Img_Player"
									+ "*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() + CENTRE_512 + 
									pastAndCurrData.get(i).getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION  + "\0");
						} else {
							if (!new File("\\\\" + config.getIpAddress() + "\\c\\Images\\KCL\\Photos\\" + team.getTeamBadge() + CENTRE_512 + pastAndCurrData.get(i).getPlayer().getPhoto() + 
									KabaddiUtil.PNG_EXTENSION).exists()) {
								
							}
							
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$Player_Grp$Img_Player"
									+ "*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge()  + CENTRE_512 + 
									pastAndCurrData.get(i).getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION  + "\0");
						}
						
						
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$Player_Grp$Img_Logo"
								+ "*TEXTURE*IMAGE SET " + logo_path + team.getTeamBadge() + "\0");
						
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$Player_Grp"
								+ "$Img_Base01*TEXTURE*IMAGE SET " + base_path1 + team.getTeamBadge() + "\0");
						
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
								+ "$Img_Base02*TEXTURE*IMAGE SET " + base_path2 + team.getTeamBadge() + "\0");
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
								+ "$Img_Text02*TEXTURE*IMAGE SET " + text_path2 + team.getTeamBadge() + "\0");
						
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
								+ "$Txt_StatValue1*GEOM*TEXT SET " + pastAndCurrData.get(i).getTotalTacklePoints() + "\0");
						print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
								+ "$Txt_StatValue3*GEOM*TEXT SET " + pastAndCurrData.get(i).getHighFive() + "\0");
						
//						if(pastAndCurrData.get(i).getTotalTackles() > 0) {
//							double sr_val = (((double)pastAndCurrData.get(i).getTotalTacklePoints() / (double)pastAndCurrData.get(i).getTotalTackles()) * 100);
//							
//							if(sr_val > 0) {
//								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
//										+ "$Txt_StatValue3*GEOM*TEXT SET " + (int)sr_val + "\0");
//							}else {
//								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
//										+ "$Txt_StatValue3*GEOM*TEXT SET -\0");
//							}
//						}else {
//							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + (i+1) + "$Data_All$StatValueGrp"
//									+ "$Txt_StatValue3*GEOM*TEXT SET -\0");
//						}
					}
					break;

				case "TOP_5":
					for(int j =1; j<=2; j++) {
						
						if(j==1) {
							selectplayer = "$Highlight";
						}else if(j==2) {
							selectplayer = "$DeHighlight";
						}
						
						for(int i=0; i<5; i++) {

							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer + "$Txt_Name"
									+ "*GEOM*TEXT SET " + pastAndCurrData.get(i).getPlayer().getFull_name() + "\0");
							
							for(Team tm : kabaddiService.getTeams()) {
								if(Integer.valueOf(tm.getTeamApiId()) == pastAndCurrData.get(i).getTeamId()) {
									team = tm;
									break;
								}
							}
							
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer + "$Txt_TeamName"
									+ "*GEOM*TEXT SET " + team.getTeamName1() + "\0");
							
							if(selectplayer.equalsIgnoreCase("$Highlight")) {
								if(i==0) {
									print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$RightDataAll$Player_All"
											+ "$Img_Base01*TEXTURE*IMAGE SET " + base_path1 + team.getTeamBadge() + "\0");
									print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$RightDataAll$Player_All"
											+ "$Img_Base02*TEXTURE*IMAGE SET " + base_path2 + team.getTeamBadge() + "\0");
									
									if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
										print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$RightDataAll$Img_Player"
												+ "*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() + CENTRE_512 + 
												pastAndCurrData.get(i).getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION  + "\0");
									} else {
										if (!new File("\\\\" + config.getIpAddress() + "\\c\\Images\\KCL\\Photos\\" + team.getTeamBadge() + CENTRE_512 + pastAndCurrData.get(i).getPlayer().getPhoto() + 
												KabaddiUtil.PNG_EXTENSION).exists()) {
											
										}
										print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$RightDataAll$Img_Player"
												+ "*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge()  + CENTRE_512 + 
												pastAndCurrData.get(i).getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION  + "\0");
									}
								}
								
								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer
										+ "$Img_Base01*TEXTURE*IMAGE SET " + base_path1 + team.getTeamBadge() + "\0");
								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer
										+ "$Img_Text01*TEXTURE*IMAGE SET " + text_path1 + team.getTeamBadge() + "\0");
								
								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer
										+ "$Img_Base02*TEXTURE*IMAGE SET " + base_path2 + team.getTeamBadge() + "\0");
								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer
										+ "$Img_Text02*TEXTURE*IMAGE SET " + text_path2 + team.getTeamBadge() + "\0");
							}
							
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + (i+1) + selectplayer + "$Txt_StatValue"
									+ "*GEOM*TEXT SET " + pastAndCurrData.get(i).getTotalTacklePoints() + "\0");
						}
					}
					break;
				}
				
				break;
			case "ALL_ROUNDER":
				team = null;
				row = 0;
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Select_Bottom$Option4$txt_Info"
						+ "*GEOM*TEXT SET TOP ALL-ROUNDER\0");
				
				Collections.sort(pastAndCurrData, new KabaddiFunctions.TotalPointComparator());
				for(PlayerPreMatchData data : pastAndCurrData) {
					row = row + 1;
					
					switch (which_gfx.toUpperCase()) {
					case "TOP_3":
						if(row <= 3) {
							
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + row + "$Data_All$StatValueGrp"
									+ "$Txt_StatHead1*GEOM*TEXT SET " + "RAID PTS" + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + row + "$Data_All$StatValueGrp"
									+ "$Txt_StatHead2*GEOM*TEXT SET " + "TACKLE PTS" + "\0");
							
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + row + "$Header$txt_Text01"
									+ "*GEOM*TEXT SET " + row + "\0");
							
//							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + row + 
//									"$Txt06*GEOM*TEXT SET HIGH 5s\0");
							
							if(data.getPlayer().getSurname() != null) {
								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + row + "$Header$Img_Text02"
										+ "*GEOM*TEXT SET " + data.getPlayer().getFirstname() + "\0");
								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + row + "$Header$txt_Name"
										+ "*GEOM*TEXT SET " + data.getPlayer().getSurname() + "\0");
							}else {
								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + row + "$Header$Img_Text02"
										+ "*GEOM*TEXT SET \0");
								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + row + "$Header$txt_Name"
										+ "*GEOM*TEXT SET " + data.getPlayer().getFirstname() + "\0");
							}
							
							team = kabaddiService.getTeams().stream().filter(tms -> Integer.valueOf(tms.getTeamApiId()) == data.getTeamId()).findAny().orElse(null);
							
							if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + row + "$Data_All$Player_Grp$Img_Player"
										+ "*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() + CENTRE_512 + 
										data.getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION  + "\0");
							} else {
								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + row + "$Data_All$Player_Grp$Img_Player"
										+ "*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge()  
										+ CENTRE_512 + data.getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION  + "\0");
							}
							
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + row + "$Data_All$Player_Grp$Img_Logo"
									+ "*TEXTURE*IMAGE SET " + logo_path + team.getTeamBadge() + "\0");
							
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + row + "$Data_All$Player_Grp"
									+ "$Img_Base01*TEXTURE*IMAGE SET " + base_path1 + team.getTeamBadge() + "\0");
							
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + row + "$Data_All$StatValueGrp"
									+ "$Img_Base02*TEXTURE*IMAGE SET " + base_path2 + team.getTeamBadge() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + row + "$Data_All$StatValueGrp"
									+ "$Img_Text02*TEXTURE*IMAGE SET " + text_path2 + team.getTeamBadge() + "\0");
							
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + row + "$Data_All$StatValueGrp"
									+ "$Txt_StatValue1*GEOM*TEXT SET " + data.getTotalRaidPoints() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + row + "$Data_All$StatValueGrp"
									+ "$Txt_StatValue3*GEOM*TEXT SET " + data.getTotalTacklePoints() + "\0");
//							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + row + 
//									"$3Data$Txt07*GEOM*TEXT SET " + data.getHighFive() + "\0");
							
						}
						break;

					case "TOP_5":
						if(row <= 5) {
							
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + row + "$Data_All$StatValueGrp"
									+ "$Txt_StatHead1*GEOM*TEXT SET " + "RAID PTS" + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + row + "$Data_All$StatValueGrp"
									+ "$Txt_StatHead2*GEOM*TEXT SET " + "TACKLE PTS" + "\0");
							
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + row + "$Header$txt_Text01"
									+ "*GEOM*TEXT SET " + row + "\0");
							
//							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + row + 
//									"$Txt06*GEOM*TEXT SET HIGH 5s\0");
							
							if(data.getPlayer().getSurname() != null) {
								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + row + "$Header$Img_Text02"
										+ "*GEOM*TEXT SET " + data.getPlayer().getFirstname() + "\0");
								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + row + "$Header$txt_Name"
										+ "*GEOM*TEXT SET " + data.getPlayer().getSurname() + "\0");
							}else {
								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + row + "$Header$Img_Text02"
										+ "*GEOM*TEXT SET " + data.getPlayer().getFirstname() + "\0");
								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + row + "$Header$txt_Name"
										+ "*GEOM*TEXT SET \0");
							}
							
							team = kabaddiService.getTeams().stream().filter(tms -> Integer.valueOf(tms.getTeamApiId()) == data.getTeamId()).findAny().orElse(null);
							
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + row + selectplayer + "$RightDataAll$Player_All"
									+ "$Img_Base01*TEXTURE*IMAGE SET " + base_path1 + team.getTeamBadge() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$Line" + row + selectplayer + "$RightDataAll$Player_All"
									+ "$Img_Base02*TEXTURE*IMAGE SET " + base_path2 + team.getTeamBadge() + "\0");
							
							if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$RightDataAll$Img_Player"
										+ "*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() + CENTRE_512 + 
										data.getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION  + "\0");
							} else {
								if (!new File("\\\\" + config.getIpAddress() + "\\c\\Images\\KCL\\Photos\\" + team.getTeamBadge() + CENTRE_512 + data.getPlayer().getPhoto() + 
										KabaddiUtil.PNG_EXTENSION).exists()) {
									
								}
								print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top5$RightDataAll$Img_Player"
										+ "*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge()  + CENTRE_512 + 
										data.getPlayer().getPhoto() + KabaddiUtil.PNG_EXTENSION  + "\0");
							}
							
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + row + "$Data_All$Player_Grp$Img_Logo"
									+ "*TEXTURE*IMAGE SET " + logo_path + team.getTeamBadge() + "\0");
							
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + row + "$Data_All$Player_Grp"
									+ "$Img_Base01*TEXTURE*IMAGE SET " + base_path1 + team.getTeamBadge() + "\0");
							
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + row + "$Data_All$StatValueGrp"
									+ "$Img_Base02*TEXTURE*IMAGE SET " + base_path2 + team.getTeamBadge() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + row + "$Data_All$StatValueGrp"
									+ "$Img_Text02*TEXTURE*IMAGE SET " + text_path2 + team.getTeamBadge() + "\0");
							
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + row + "$Data_All$StatValueGrp"
									+ "$Txt_StatValue1*GEOM*TEXT SET " + data.getTotalRaidPoints() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Top3$Line" + row + "$Data_All$StatValueGrp"
									+ "$Txt_StatValue3*GEOM*TEXT SET " + data.getTotalTacklePoints() + "\0");
//							print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Leaderboard$DataAll$Details$" + row + 
//									"$3Data$Txt07*GEOM*TEXT SET " + data.getHighFive() + "\0");
							
						}
						break;
					}
				}
				break;	
			}
		}
	}
	public void populateFFMatchStats(PrintWriter print_writer,String viz_scene, Match match, Configurations config,
			KabaddiService ks) throws InterruptedException, IOException, SAXException, ParserConfigurationException, FactoryConfigurationError
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
					+ "*FUNCTION*Omo*vis_con SET 9\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Select_Bottom"
					+ "*FUNCTION*Omo*vis_con SET 2\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$LeftSide$Side1$Select_LeftSide"
					+ "*FUNCTION*Omo*vis_con SET 2\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$RightSide$Side1$Select_RightSide"
					+ "*FUNCTION*Omo*vis_con SET 2\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Back_All$Main_Base_grp$Select_TLogo"
					+ "*FUNCTION*Omo*vis_con SET 1\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Summary$Logo_Grp$LeftDataAll$Img_Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Summary$Logo_Grp$RightDataAll$Img_Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + match.getAwayTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$LeftSide$Side1"
					+ "$Mascot$HomeMascot*TEXTURE*IMAGE SET " + mascot_left_path + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$RightSide$Side1"
					+ "$Mascot$HomeMascot*TEXTURE*IMAGE SET " + mascot_right_path + match.getAwayTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$LeftSide$Side1"
					+ "$Mascot_Big$HomeMascot*TEXTURE*IMAGE SET " + mascot_left_path + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$RightSide$Side1"
					+ "$Mascot_Big$HomeMascot*TEXTURE*IMAGE SET " + mascot_right_path + match.getAwayTeam().getTeamBadge() + "\0");
			
			
			if(match.getHomeTeamScore() > match.getAwayTeamScore()) {
				print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$LeftSide$Side1$Select_LeftSide"
						+ "*FUNCTION*Omo*vis_con SET 3\0");
			}else if(match.getHomeTeamScore() < match.getAwayTeamScore()) {
				print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$RightSide$Side1$Select_RightSide"
						+ "*FUNCTION*Omo*vis_con SET 3\0");
			}
			
			if(match.getClock().getMatchHalves().equalsIgnoreCase(KabaddiUtil.FIRST)) {
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Summary$Header$txt_Text01"
						+ "*GEOM*TEXT SET " + "FIRST HALF" + "\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase(KabaddiUtil.SECOND)) {
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Summary$Header$txt_Text01"
						+ "*GEOM*TEXT SET " + "SECOND HALF" + "\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("extra1")) {
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Summary$Header$txt_Text01"
						+ "*GEOM*TEXT SET " + "TIE BREAKER" + "\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("extra2")) {
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Summary$Header$txt_Text01"
						+ "*GEOM*TEXT SET " + "GOLDEN RAID" + "\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("half")) {
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Summary$Header$txt_Text01"
						+ "*GEOM*TEXT SET " + "HALF TIME" + "\0");
			}else if(match.getClock().getMatchHalves().equalsIgnoreCase("full")) {
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Summary$Header$txt_Text01"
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
			
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Option3$txt_Info"
					+ "*GEOM*TEXT SET " + match.getHomeTeam().getTeamName2() + "\r\n" + 
						match.getHomeTeam().getTeamName3() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Option3$txt_Info02"
					+ "*GEOM*TEXT SET " + match.getAwayTeam().getTeamName2() + "\r\n"
							+ match.getAwayTeam().getTeamName3() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Option3$txt_Info03"
					+ "*GEOM*TEXT SET " + match.getHomeTeamScore() + "-" + match.getAwayTeamScore() + "\0");
			
			
			if(match.getClock().getMatchHalves().equalsIgnoreCase("extra1")) {
				for(VariousText vartext : ks.getVariousTexts()) {
					if(vartext.getVariousType().equalsIgnoreCase("ScoreLineScore") && vartext.getUseThis().toUpperCase().equalsIgnoreCase(KabaddiUtil.YES)) {
						print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Option3$txt_Info03"
								+ "*GEOM*TEXT SET " + vartext.getVariousText() + "(" + match.getHomeTeamScore() + ") - " + 
								vartext.getVariousText() + "(" + match.getAwayTeamScore() + ")" + "\0");
					}
				}
				
			}
			
			for(int i=1;i<= 4; i++) {
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Summary$Line" + i + "$Home_Grp"
						+ "$Img_Base01*TEXTURE*IMAGE SET " + base_path1 + match.getHomeTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Summary$Line" + i + "$Home_Grp"
						+ "$Img_Text01*TEXTURE*IMAGE SET " + text_path1 + match.getHomeTeam().getTeamBadge() + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Summary$Line" + i + "$Away_Grp"
						+ "$Img_Base01*TEXTURE*IMAGE SET " + base_path1 + match.getAwayTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Summary$Line" + i + "$Away_Grp"
						+ "$Img_Text01*TEXTURE*IMAGE SET " + text_path1 + match.getAwayTeam().getTeamBadge() + "\0");
			}
			
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Summary$Line1$Txt_StatHead"
					+ "*GEOM*TEXT SET " + "RAID POINTS" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Summary$Line2$Txt_StatHead"
					+ "*GEOM*TEXT SET " + "TACKLE POINTS" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Summary$Line3$Txt_StatHead"
					+ "*GEOM*TEXT SET " + "EXTRAS" + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Summary$Line4$Txt_StatHead"
					+ "*GEOM*TEXT SET " + "ALL OUT POINTS" + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Summary$Line1$Home_Grp$Txt_StatValue"
					+ "*GEOM*TEXT SET " + match.getApi_Match().getHomeTeamStats().getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Summary$Line2$Home_Grp$Txt_StatValue"
					+ "*GEOM*TEXT SET " + match.getApi_Match().getHomeTeamStats().getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Summary$Line3$Home_Grp$Txt_StatValue"
					+ "*GEOM*TEXT SET " + match.getApi_Match().getHomeTeamStats().getPoints().get(0).getExtra_points() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Summary$Line4$Home_Grp$Txt_StatValue"
					+ "*GEOM*TEXT SET " + match.getApi_Match().getHomeTeamStats().getPoints().get(0).getAll_out_points() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Summary$Line1$Away_Grp$Txt_StatValue"
					+ "*GEOM*TEXT SET " + match.getApi_Match().getAwayTeamStats().getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Summary$Line2$Away_Grp$Txt_StatValue"
					+ "*GEOM*TEXT SET " + match.getApi_Match().getAwayTeamStats().getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Summary$Line3$Away_Grp$Txt_StatValue"
					+ "*GEOM*TEXT SET " + match.getApi_Match().getAwayTeamStats().getPoints().get(0).getExtra_points() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Summary$Line4$Away_Grp$Txt_StatValue"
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
	
	public void populateFFPhase(PrintWriter print_writer, Match match, Configurations config) throws InterruptedException, 
		IOException, SAXException, ParserConfigurationException, FactoryConfigurationError
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
					+ "*FUNCTION*Omo*vis_con SET 4\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Select_Bottom"
					+ "*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$LeftSide$Side1$Select_LeftSide"
					+ "*FUNCTION*Omo*vis_con SET 2\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$RightSide$Side1$Select_RightSide"
					+ "*FUNCTION*Omo*vis_con SET 2\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Back_All$Main_Base_grp$Select_TLogo"
					+ "*FUNCTION*Omo*vis_con SET 1\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$txt_Info02"
					+ "*GEOM*TEXT SET " + match.getMatchIdent() + " | PHASE WISE"+ "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$PhaseWise$Logo_Grp$LeftDataAll$"
					+ "$Txt_Score*GEOM*TEXT SET " + match.getHomeTeamScore() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$PhaseWise$Logo_Grp$RightDataAll$"
					+ "$Txt_Score*GEOM*TEXT SET " + match.getAwayTeamScore() + "\0");
			
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$PhaseWise$Logo_Grp$LeftDataAll$"
					+ "$Img_Logo*TEXTURE*IMAGE SET " + logo_path + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$PhaseWise$Logo_Grp$RightDataAll$"
					+ "$Img_Logo*TEXTURE*IMAGE SET " + logo_path + match.getAwayTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$LeftSide$Side1$HomeMascot"
					+ "*TEXTURE*IMAGE SET "+ mascot_left_path + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$RightSide$Side1$HomeMascot"
					+ "*TEXTURE*IMAGE SET "+ mascot_right_path + match.getAwayTeam().getTeamBadge() + "\0");
			
			for(int i=1;i<=7;i+=2) {
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$PhaseWise$Bars$Bars$" + i
						+ "$Bar$Img_Base1*TEXTURE*IMAGE SET " + base_path2 + match.getHomeTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$PhaseWise$Bars$Bars$" + i
						+ "$Bar$Img_Base2*TEXTURE*IMAGE SET " + base_path1 + match.getHomeTeam().getTeamBadge() + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$PhaseWise$Bars$Bars$" + i
						+ "$Score$Img_Text1*TEXTURE*IMAGE SET " + text_path1 + match.getHomeTeam().getTeamBadge() + "\0");
			}
			
			for(int i=2;i<=8;i+=2) {
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$PhaseWise$Bars$Bars$" + i
						+ "$Bar$Img_Base1*TEXTURE*IMAGE SET " + base_path2 + match.getAwayTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$PhaseWise$Bars$Bars$" + i
						+ "$Bar$Img_Base2*TEXTURE*IMAGE SET " + base_path1 + match.getAwayTeam().getTeamBadge() + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$PhaseWise$Bars$Bars$" + i
						+ "$Score$Img_Text1*TEXTURE*IMAGE SET " + text_path1 + match.getAwayTeam().getTeamBadge() + "\0");
			}
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$PhaseWise$Bars$Overs_Axis$"
					+ "$Select_Phase_Text$txt_1*GEOM*TEXT SET 1-10\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$PhaseWise$Bars$Overs_Axis$"
					+ "$Select_Phase_Text$txt_2*GEOM*TEXT SET 11-20\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$PhaseWise$Bars$Overs_Axis$"
					+ "$Select_Phase_Text$txt_3*GEOM*TEXT SET 21-30\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$PhaseWise$Bars$Overs_Axis$"
					+ "$Select_Phase_Text$txt_4*GEOM*TEXT SET 31-40\0");
			
			int maxRuns = 0;
			double lngth = 0;
			List<String> PhasedData = processPhaseData(match);
			for (int j = 0; j <= PhasedData.size()-1; j++) {
				
				if(Integer.valueOf(PhasedData.get(j)) > maxRuns){
					maxRuns = Integer.valueOf(PhasedData.get(j));
				}
				
				while (maxRuns % 4 != 0) {     // 4 label in y-axis
			 		maxRuns = maxRuns + 1;    // keep incrementing till max runs is divisible by 4.
				}
			}
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$PhaseWise$Bars$Overs_Axis$"
					+ "$Select_Phase_Text*FUNCTION*Omo*vis_con SET " + PhasedData.size() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$PhaseWise$Bars$Bars$"
					+ "$Select_Phase*FUNCTION*Omo*vis_con SET " + PhasedData.size() + "\0");
			
			System.out.println();
			for (int j = 0; j <= PhasedData.size()-1; j++) {
				
				lngth = ((1.0 * Integer.valueOf(PhasedData.get(j))) / maxRuns);
				
				if(PhasedData.get(j).equalsIgnoreCase("0")) {
					print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$PhaseWise$Bars$Bars$" + (j+1)
							+ "$Score$Txt_Score*GEOM*TEXT SET \0");
				}else {
					print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$PhaseWise$Bars$Bars$" + (j+1)
							+ "$Score$Txt_Score*GEOM*TEXT SET " + PhasedData.get(j) + "\0");
				}
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$PhaseWise$Bars$Bars$" + (j+1)
						+ "$obj_ScaleY*TRANSFORMATION*SCALING*Y SET " + lngth + "\0");
				
			}
		}
	}
	public void populateFFTeams(PrintWriter print_writer,String viz_scene, Match match, KabaddiService kabaddiServices, Configurations config) throws InterruptedException, IOException, SAXException, ParserConfigurationException, FactoryConfigurationError
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			int row = 0,rowId = 0;
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
					+ "*FUNCTION*Omo*vis_con SET 8\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Select_Bottom"
					+ "*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$LeftSide$Side1$Select_LeftSide"
					+ "*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$RightSide$Side1$Select_RightSide"
					+ "*FUNCTION*Omo*vis_con SET 0\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Back_All$Main_Base_grp$Select_TLogo"
					+ "*FUNCTION*Omo*vis_con SET 1\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$txt_Info02"
					+ "*GEOM*TEXT SET TEAMS\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Teams$Header$txt_Text01"
					+ "*GEOM*TEXT SET " + match.getTournament() + "\0");
			
			for(Team tm : kabaddiServices.getTeams()) {
				row = row + 1;
				rowId = rowId + 1;
				if(row <= 4) {
					print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Teams$"
							+ "Top$" + row + "$Img_Logo*TEXTURE*IMAGE SET "+ logo_path + tm.getTeamBadge() + "\0");
				}else if(row > 4) {
					print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Teams$"
							+ "Bottom$" + rowId + "$Img_Logo*TEXTURE*IMAGE SET "+ logo_path + tm.getTeamBadge() + "\0");
				}
				
				if(row == 4) {
					rowId = 0;
				}
			}
		}
	}
	public void populateFFDoubleTeams(PrintWriter print_writer,String viz_scene, Match match, Configurations config, KabaddiService kabaddiService) throws InterruptedException, IOException, SAXException, ParserConfigurationException, FactoryConfigurationError
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			String Cap = "";
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
					+ "*FUNCTION*Omo*vis_con SET 2\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Select_Bottom"
					+ "*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$LeftSide$Side1$Select_LeftSide"
					+ "*FUNCTION*Omo*vis_con SET 2\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$RightSide$Side1$Select_RightSide"
					+ "*FUNCTION*Omo*vis_con SET 2\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Back_All$Main_Base_grp$Select_TLogo"
					+ "*FUNCTION*Omo*vis_con SET 0\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1"
					+ "$Playing7$Logo_Grp$RightDataAll*ACTIVE SET 1\0");
//			if(kabaddiService.getStaffs().size() > 0) {
//				for(Staff st : kabaddiService.getStaffs()) {
//					if(st.getClubId() == match.getHomeTeam().getTeamId()) {
//						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Playing7$DataAll$HomeTeam$1" 
//								+ "$Header$Txt01*GEOM*TEXT SET " + st.getRole() + ": " + st.getName() + "\0");
//					}
//					if(st.getClubId() == match.getAwayTeam().getTeamId()) {
//						print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Playing7$DataAll$AwayTeam$1" 
//								+ "$Header$Txt01*GEOM*TEXT SET " + st.getRole() + ": " + st.getName() + "\0");
//					}
//				}
//			}
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$Select_Logo_Pos"
					+ "*FUNCTION*Omo*vis_con SET 0\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$Select_Logo_Pos$Both$LeftDataAll$Img_Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$Select_Logo_Pos$Both$RightDataAll$Img_Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + match.getAwayTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$LeftSide$Side1$HomeMascot"
					+ "*TEXTURE*IMAGE SET "+ mascot_left_path + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$RightSide$Side1$HomeMascot"
					+ "*TEXTURE*IMAGE SET "+ mascot_right_path + match.getAwayTeam().getTeamBadge() + "\0");
			
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$Logo_Grp$LeftDataAll$Img_Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$Logo_Grp$RightDataAll$Img_Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + match.getAwayTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$txt_Info02"
					+ "*GEOM*TEXT SET " + match.getMatchIdent() + " | STARTING 7"+ "\0");
			
			for(int j=1;j<=7;j++) {
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$RightDataAll$Line" + j + 
						"*ACTIVE SET 0\0");
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$LeftDataAll$Line" + j + 
						"*ACTIVE SET 0\0");
			}
			
			for(int i=0;i<=match.getHomeSquad().size()-1;i++) {
				
				if(match.getHomeSquad().get(i).getCaptain().equalsIgnoreCase(KabaddiUtil.CAPTAIN)) {
					Cap = " (C)";
				}else {
					Cap = "";
				}
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$LeftDataAll$Line" + (i+1) + 
						"*ACTIVE SET 1\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$LeftDataAll$Line" + (i+1) + 
						"$Img_Base01*TEXTURE*IMAGE SET " + base_path1 + match.getHomeTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$LeftDataAll$Line" + (i+1) + 
						"$Img_Text01*TEXTURE*IMAGE SET " + text_path1 + match.getHomeTeam().getTeamBadge() + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$LeftDataAll$Line" + (i+1) + 
						"$Img_Base02*TEXTURE*IMAGE SET " + base_path2 + match.getHomeTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$LeftDataAll$Line" + (i+1) + 
						"$Img_Text02*TEXTURE*IMAGE SET " + text_path2 + match.getHomeTeam().getTeamBadge() + "\0");
				
//				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Playing7$DataAll$HomeTeam$" + (i+1) 
//						+ "$Txt01*GEOM*TEXT SET " + match.getHomeSquad().get(i).getJersey_number() + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$LeftDataAll$Line" + (i+1) + 
						"$Img_Text01$Txt_StatHead*GEOM*TEXT SET " + match.getHomeSquad().get(i).getFull_name() + Cap + "\0");
				
				if(match.getHomeSquad().get(i).getRole() != null) {
					print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$LeftDataAll$Line" + (i+1) + 
							"$StatValueGrp$Txt_StatValue*GEOM*TEXT SET " + match.getHomeSquad().get(i).getRole().toUpperCase() + "\0");
				}else {
					print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$LeftDataAll$Line" + (i+1) + 
							"$StatValueGrp$Txt_StatValue*GEOM*TEXT SET \0");
				}
			}
			
			for(int i=0;i<=match.getAwaySquad().size()-1;i++) {
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$RightDataAll$Line" + (i+1) + 
						"*ACTIVE SET 1\0");
				
				if(match.getAwaySquad().get(i).getCaptain().equalsIgnoreCase(KabaddiUtil.CAPTAIN)) {
					Cap = " (C)";
				}else {
					Cap = "";
				}
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$RightDataAll$Line" + (i+1) + 
						"$Img_Base01*TEXTURE*IMAGE SET " + base_path1 + match.getAwayTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$RightDataAll$Line" + (i+1) + 
						"$Img_Text01*TEXTURE*IMAGE SET " + text_path1 + match.getAwayTeam().getTeamBadge() + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$RightDataAll$Line" + (i+1) + 
						"$Img_Base02*TEXTURE*IMAGE SET " + base_path2 + match.getAwayTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$RightDataAll$Line" + (i+1) + 
						"$Img_Text02*TEXTURE*IMAGE SET " + text_path2 + match.getAwayTeam().getTeamBadge() + "\0");
				
//				print_writer.println("-1 RENDERER*TREE*$Main$AllGFX$Side01$Playing7$DataAll$AwayTeam$" + (i+1) 
//						+ "$Txt01*GEOM*TEXT SET " + match.getAwaySquad().get(i).getJersey_number() + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$RightDataAll$Line" + (i+1) + 
						"$Img_Text01$Txt_StatHead*GEOM*TEXT SET " + match.getAwaySquad().get(i).getFull_name() + Cap + "\0");
				
				if(match.getAwaySquad().get(i).getRole() != null) {
					print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$RightDataAll$Line" + (i+1) + 
							"$StatValueGrp$Txt_StatValue*GEOM*TEXT SET " + match.getAwaySquad().get(i).getRole().toUpperCase() + "\0");
				}else {
					print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$RightDataAll$Line" + (i+1) + 
							"$StatValueGrp$Txt_StatValue*GEOM*TEXT SET \0");
				}
			}
		}
	}
	public void populateFFPlayerProfile(PrintWriter print_writer,List<PlayerPreMatchData> playerPreMatchData,String viz_scene, int playerId, String MatchType, 
			String RoleType,String showData,String PhotoOrVideo, Match match, Configurations config, int WhichSide, KabaddiService kabaddiservice) 
					throws InterruptedException, IOException, SAXException, ParserConfigurationException, FactoryConfigurationError
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$select_GraphicsType"
					+ "*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side" + WhichSide + "$Select_Bottom"
					+ "*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$RightSide$Side" + WhichSide + "$Select_RightSide"
					+ "*FUNCTION*Omo*vis_con SET 2\0");
			
			Player player = kabaddiservice.getAllPlayer().stream().filter(plyrs -> plyrs.getPlayerId() == playerId).findAny().orElse(null);
			Team team = kabaddiservice.getTeams().stream().filter(tms -> tms.getTeamId() == player.getTeamId()).findAny().orElse(null);
			
			if(player.getSurname() != null) {
				print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$Header$txt_Text01*GEOM*TEXT SET " + player.getFirstname() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$Header$Img_Text02*GEOM*TEXT SET " + player.getSurname() + "\0");
			}else {
				print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$Header$txt_Text01*GEOM*TEXT SET " + "" + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$Header$Img_Text02*GEOM*TEXT SET " + 
						player.getFirstname() + "\0");
			}
				
			print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$Data_Grp$RightDataAll$Img_Logo"
							+ "*TEXTURE*IMAGE SET "+ logo_path + team.getTeamBadge() + "\0");
			
			switch (PhotoOrVideo) {
			case "WITH_VIDEO":
				print_writer.println("-1 RENDERER*TREE*$Main$Profile_Player_Video$LeftSide$Side" + WhichSide + "$playerVdieo_Grp$Img_Base1*FUNCTION*imageClip"
						+ "*imageLoadFileName SET C:\\Videos\\KCL_2026\\Players\\" + team.getTeamBadge() + "\\" + player.getPhoto() + "\\0000.vbn" + "\0");
				break;
			default:
				print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$LeftSide$Side" + WhichSide + "$Select_LeftSide*FUNCTION*Omo*vis_con SET 1\0");
				if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
					print_writer.println("-1 RENDERER*TREE*$Main$Front$LeftSide$Side" + WhichSide + "$img_PlayerImage*TEXTURE*IMAGE SET " + photo_path 
							+ team.getTeamBadge() + LEFT_1024 + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				} else {
					print_writer.println("-1 RENDERER*TREE*$Main$Front$LeftSide$Side" + WhichSide + "$img_PlayerImage*TEXTURE*IMAGE SET " + "\\\\" 
							+ config.getIpAddress() + local_photo_path + team.getTeamBadge() + LEFT_1024 + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				}
				break;
			}
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$RightSide$Side" + WhichSide + "$HomeMascot*TEXTURE*IMAGE SET "+ mascot_right_path + team.getTeamBadge() + "\0");
			
			for(int j=1;j<=4;j++) {
				print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line" + j + "$Img_Base01"
						+ "*TEXTURE*IMAGE SET " + base_path1 + team.getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line" + j + "$Img_Text01"
						+ "*TEXTURE*IMAGE SET " + text_path1 + team.getTeamBadge() + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line" + j + "$Img_Base02"
						+ "*TEXTURE*IMAGE SET " + base_path2 + team.getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line" + j + "$Img_Text02"
						+ "*TEXTURE*IMAGE SET " + text_path2 + team.getTeamBadge() + "\0");
			}
			
			switch (MatchType.toUpperCase()) {
			case "MATCH":
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$txt_Info02"
						+ "*GEOM*TEXT SET TONIGHT\0");
				print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$Header$txt_Name"
						+ "*GEOM*TEXT SET " + "THIS MATCH" + "\0");
				
				switch(RoleType.toUpperCase()) {
				case "RAIDER":
					print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$Header$txt_Name"
							+ "*GEOM*TEXT SET " + "RAIDER" + "\0");
					
					print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line4"
							+ "*ACTIVE SET 0\0");
					
					print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line1$Txt_StatHead"
							+ "*GEOM*TEXT SET " + "RAIDS"+ "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line2$Txt_StatHead"
							+ "*GEOM*TEXT SET " + "RAID POINTS" + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line3$Txt_StatHead"
							+ "*GEOM*TEXT SET " + "RAID SR" + "\0");
					
					for(PlayerStats plyrStat : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
						if(plyrStat.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line1$Txt_StatValue"
									+ "*GEOM*TEXT SET " + plyrStat.getRaids().get(0).getTotalRaids() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line2$Txt_StatValue"
									+ "*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
							if(plyrStat.getRaids().get(0).getTotalRaids() > 0) {
								double sr_val = (((double)plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() / 
										(double)plyrStat.getRaids().get(0).getTotalRaids()) * 100);
								System.out.println(sr_val);
								
								if(sr_val > 0) {
									print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line3$Txt_StatValue"
											+ "*GEOM*TEXT SET " + (int)sr_val + "\0");
								}else {
									print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line3$Txt_StatValue"
											+ "*GEOM*TEXT SET " + "-" + "\0");
								}
							}else {
								print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line3$Txt_StatValue"
										+ "*GEOM*TEXT SET " + "-" + "\0");
							}
						}
					}
					
					for(PlayerStats plyrStat : match.getApi_Match().getAwayTeamStats().getPlayerStats()) {
						if(plyrStat.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line1$Txt_StatValue"
									+ "*GEOM*TEXT SET " + plyrStat.getRaids().get(0).getTotalRaids() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line2$Txt_StatValue"
									+ "*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
							if(plyrStat.getRaids().get(0).getTotalRaids() > 0) {
								double sr_val = (((double)plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() / 
										(double)plyrStat.getRaids().get(0).getTotalRaids()) * 100);
								
								if(sr_val > 0) {
									print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line3$Txt_StatValue"
											+ "*GEOM*TEXT SET " + (int)sr_val + "\0");
								}else {
									print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line3$Txt_StatValue"
											+ "*GEOM*TEXT SET " + "-" + "\0");
								}
							}else {
								print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line3$Txt_StatValue"
										+ "*GEOM*TEXT SET " + "-" + "\0");
							}
						}
					}
					break;
				case "DEFENDER":
					print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$Header$txt_Name"
							+ "*GEOM*TEXT SET DEFENDER\0");
					
					print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line4"
							+ "*ACTIVE SET 0\0");
					
					print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line1$Txt_StatHead"
							+ "*GEOM*TEXT SET " + "TACKLES"+ "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line2$Txt_StatHead"
							+ "*GEOM*TEXT SET " + "TACKLES POINTS" + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line3$Txt_StatHead"
							+ "*GEOM*TEXT SET " + "TACKLES SR" + "\0");
					
					for(PlayerStats plyrStat : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
						if(plyrStat.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line1$Txt_StatValue"
									+ "*GEOM*TEXT SET " + plyrStat.getTackles().get(0).getTotalTackles() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line2$Txt_StatValue"
									+ "*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
							
							if(plyrStat.getTackles().get(0).getTotalTackles() > 0) {
								double sr_val = (((double)plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() / 
										(double)plyrStat.getTackles().get(0).getTotalTackles()) * 100);
								
								if(sr_val > 0) {
									print_writer.println("-1RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line3$Txt_StatValue"
											+ "*GEOM*TEXT SET " + (int)sr_val + "\0");
								}else {
									print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line3$Txt_StatValue"
											+ "*GEOM*TEXT SET " + "-" + "\0");
								}
							}else {
								print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line3$Txt_StatValue"
										+ "*GEOM*TEXT SET " + "-" + "\0");
							}
						}
					}
					for(PlayerStats plyrStat : match.getApi_Match().getAwayTeamStats().getPlayerStats()) {
						if(plyrStat.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line1$Txt_StatValue"
									+ "*GEOM*TEXT SET " + plyrStat.getTackles().get(0).getTotalTackles() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line2$Txt_StatValue"
									+ "*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
							
							if(plyrStat.getTackles().get(0).getTotalTackles() > 0) {
								double sr_val = (((double)plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() / 
										(double)plyrStat.getTackles().get(0).getTotalTackles()) * 100);
								
								if(sr_val > 0) {
									print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line3$Txt_StatValue"
											+ "*GEOM*TEXT SET " + (int)sr_val + "\0");
								}else {
									print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line3$Txt_StatValue"
											+ "*GEOM*TEXT SET " + "-" + "\0");
								}
							}else {
								print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line3$Txt_StatValue"
										+ "*GEOM*TEXT SET " + "-" + "\0");
							}
						}
					}
					break;
				case "ALL-ROUNDER":
					print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$Header$txt_Name"
							+ "*GEOM*TEXT SET ALL-ROUNDER\0");
					
					print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line4"
							+ "*ACTIVE SET 1\0");
					
					print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line1$Txt_StatHead"
							+ "*GEOM*TEXT SET " + "RAIDS"+ "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line2$Txt_StatHead"
							+ "*GEOM*TEXT SET " + "RAID POINTS" + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line3$Txt_StatHead"
							+ "*GEOM*TEXT SET " + "TACKLES" + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line4$Txt_StatHead"
							+ "*GEOM*TEXT SET " + "TACKLE POINTS" + "\0");
					
					for(PlayerStats plyrStat : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
						if(plyrStat.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line1$Txt_StatValue"
									+ "*GEOM*TEXT SET " + plyrStat.getRaids().get(0).getTotalRaids() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line2$Txt_StatValue"
									+ "*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
							
							print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line3$Txt_StatValue"
									+ "*GEOM*TEXT SET " + plyrStat.getTackles().get(0).getTotalTackles() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line4$Txt_StatValue"
									+ "*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
						}
					}
					
					for(PlayerStats plyrStat : match.getApi_Match().getAwayTeamStats().getPlayerStats()) {
						if(plyrStat.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line1$Txt_StatValue"
									+ "*GEOM*TEXT SET " + plyrStat.getRaids().get(0).getTotalRaids() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line2$Txt_StatValue"
									+ "*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
							
							print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line3$Txt_StatValue"
									+ "*GEOM*TEXT SET " + plyrStat.getTackles().get(0).getTotalTackles() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line4$Txt_StatValue"
									+ "*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
						}
					}
					break;
				}
				
				break;
			case "TOURNAMENT":
//				print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$Txt"
//						+ "*GEOM*TEXT SET " + "THIS SERIES" + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$txt_Info02"
						+ "*GEOM*TEXT SET TOURNAMENT\0");
				//List<PlayerPreMatchData> playerPreMatchDataList =  KabaddiFunctions.getPlayerPreMatchData(match, kabaddiservice);
				//List<PlayerPreMatchData> pastAndCurrData = KabaddiFunctions.getPastAndCurrentMatchData(playerPreMatchData, match, kabaddiservice);
				
				List<PlayerPreMatchData> pastAndCurrData = new ArrayList<PlayerPreMatchData>();
				//List<PlayerPreMatchData> playerPreMatchDataList =  KabaddiFunctions.getPlayerPreMatchData(match, kabaddiService);
				if(showData.equalsIgnoreCase("WITHOUT_CUR")) {
					pastAndCurrData = playerPreMatchData;
					
				}else if(showData.equalsIgnoreCase("WITH_CUR")) {
					pastAndCurrData = KabaddiFunctions.getPastAndCurrentMatchData(playerPreMatchData, match, kabaddiservice);
					
				}
//				print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$txt_SubHead*GEOM*TEXT SET " + 
//						match.getTournament() + "\0");
				switch(RoleType.toUpperCase()) {
				case "RAIDER":
					print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$Header$txt_Name"
							+ "*GEOM*TEXT SET RAIDER\0");
					
					print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line4"
							+ "*ACTIVE SET 1\0");
					
					print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line1$Txt_StatHead"
							+ "*GEOM*TEXT SET " + "MATCHES"+ "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line2$Txt_StatHead"
							+ "*GEOM*TEXT SET " + "RAID POINTS" + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line3$Txt_StatHead"
							+ "*GEOM*TEXT SET " + "AVG RAID POINTS" + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line4$Txt_StatHead"
							+ "*GEOM*TEXT SET " + "SUPER 10s" + "\0");
					
					for(PlayerPreMatchData pmdata : pastAndCurrData) {
						if(pmdata.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line1$Txt_StatValue"
									+ "*GEOM*TEXT SET " + pmdata.getMatches() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line2$Txt_StatValue"
									+ "*GEOM*TEXT SET " + pmdata.getTotalRaidPoints() + "\0");
							
							if(pmdata.getMatches()>0) {
								print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line3$Txt_StatValue"
										+ "*GEOM*TEXT SET " + pmdata.getTotalRaidPoints()/pmdata.getMatches() + "\0");
							}else {
								print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line3$Txt_StatValue"
										+ "*GEOM*TEXT SET " + "-" + "\0");
							}
							if(pmdata.getSuperTen() > 0) {
								print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line4$Txt_StatValue"
										+ "*GEOM*TEXT SET " + pmdata.getSuperTen() + "\0");
							}else {
								print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line4$Txt_StatValue"
										+ "*GEOM*TEXT SET " + "-" + "\0");
							}
						}
					}
					break;
				case "DEFENDER":
					print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$Header$txt_Name"
							+ "*GEOM*TEXT SET DEFENDER\0");
					
					print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line4"
							+ "*ACTIVE SET 1\0");
					
					print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line1$Txt_StatHead"
							+ "*GEOM*TEXT SET " + "MATCHES"+ "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line2$Txt_StatHead"
							+ "*GEOM*TEXT SET " + "TACKLE POINTS" + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line3$Txt_StatHead"
							+ "*GEOM*TEXT SET " + "AVG TACKLE POINTS" + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line4$Txt_StatHead"
							+ "*GEOM*TEXT SET " + "HIGH-5s" + "\0");
					
					for(PlayerPreMatchData pmdata : pastAndCurrData) {
						if(pmdata.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							
							print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line1$Txt_StatValue"
									+ "*GEOM*TEXT SET " + pmdata.getMatches() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line2$Txt_StatValue"
									+ "*GEOM*TEXT SET " + pmdata.getTotalTacklePoints() + "\0");
							if(pmdata.getMatches() > 0) {
								print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line3$Txt_StatValue"
										+ "*GEOM*TEXT SET " + pmdata.getTotalTacklePoints()/pmdata.getMatches() + "\0");
							}else {
								print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line3$Txt_StatValue"
										+ "*GEOM*TEXT SET " + "-" + "\0");
							}
							if(pmdata.getHighFive() > 0) {
								print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line4$Txt_StatValue"
										+ "*GEOM*TEXT SET " + pmdata.getHighFive() + "\0");
							}else {
								print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line4$Txt_StatValue"
										+ "*GEOM*TEXT SET " + "-" + "\0");
							}
						}
					}
					break;
				case "ALL-ROUNDER":
					print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$Header$txt_Name"
							+ "*GEOM*TEXT SET ALL-ROUNDER\0");
					
					print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line4"
							+ "*ACTIVE SET 0\0");
					
					print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line1$Txt_StatHead"
							+ "*GEOM*TEXT SET " + "MATCHES"+ "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line2$Txt_StatHead"
							+ "*GEOM*TEXT SET " + "RAID POINTS" + "\0");
					print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line3$Txt_StatHead"
							+ "*GEOM*TEXT SET " + "TACKLE POINTS" + "\0");
					
					
					for(PlayerPreMatchData pmdata : pastAndCurrData) {
						if(pmdata.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							
							print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line1$Txt_StatValue"
									+ "*GEOM*TEXT SET " + pmdata.getMatches() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line2$Txt_StatValue"
									+ "*GEOM*TEXT SET " + pmdata.getTotalRaidPoints() + "\0");
							print_writer.println("-1 RENDERER*TREE*$Main$AllGraphics$Side" + WhichSide + "$PlayerProfile$LeftDataAll$Line3$Txt_StatValue"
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
			
			int row_id=0;
			String Cap = "";
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$select_GraphicsType"
					+ "*FUNCTION*Omo*vis_con SET 5\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side" + WhichSide + "$Select_Bottom"
					+ "*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$LeftSide$Side" + WhichSide + "$Select_LeftSide"
					+ "*FUNCTION*Omo*vis_con SET 2\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$RightSide$Side" + WhichSide + "$Select_RightSide"
					+ "*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Back_All$Main_Base_grp$Select_TLogo"
					+ "*FUNCTION*Omo*vis_con SET 0\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$LeftSide$Side" + WhichSide + "$HomeMascot"
					+ "*TEXTURE*IMAGE SET "+ mascot_left_path + LineUp_Team.getTeamBadge() + "\0");
			
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Playing7_Single$Logo_Grp$Img_Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + LineUp_Team.getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side" + WhichSide + "$txt_Info02"
					+ "*GEOM*TEXT SET " + LineUp_Team.getTeamName1() + " - STARTING 7"+ "\0");
			
//			if(kabaddiservice.getStaffs().size() > 0) {
//				for(Staff st : kabaddiservice.getStaffs()) {
//					if(st.getClubId() == LineUp_Team.getTeamId()) {
//						print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side0" + WhichSide + "$Info_Grp$Txt"
//								+ "*GEOM*TEXT SET " + st.getRole() + ": " + st.getName() + "\0");
//					}
//				}
//			}
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Playing7_Single$Players$Graph$Base" + 
					"$Img_Base1*TEXTURE*IMAGE SET " + base_path1 + LineUp_Team.getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Playing7_Single$Players$Graph$Data" + 
					"$Img_Text1*TEXTURE*IMAGE SET " + text_path1 + LineUp_Team.getTeamBadge() + "\0");
			
//			for(int j=1;j<=7;j++) {
//				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$RightDataAll$Line" + j + 
//						"*ACTIVE SET 0\0");
//				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$LeftDataAll$Line" + j + 
//						"*ACTIVE SET 0\0");
//			}
			
			for(Player player : Playing_Seven) {
				 
				row_id = row_id + 1;
				
				if(player.getCaptain().equalsIgnoreCase(KabaddiUtil.CAPTAIN)) {
					Cap = " (C)";
				}else {
					Cap = "";
				}
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Playing7_Single$Players$Players_Grp$" + row_id +
						"$Img_Base1*TEXTURE*IMAGE SET " + base_path1 + LineUp_Team.getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Playing7_Single$Players$Players_Grp$" + row_id +
						"$Img_Text1*TEXTURE*IMAGE SET " + text_path1 + LineUp_Team.getTeamBadge() + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Playing7_Single$Players$Graph" + 
						"$txt_" + row_id + "*GEOM*TEXT SET " + player.getTicker_name() + Cap + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Playing7_Single$Players$Players_Grp" + 
						"$" + row_id + "$Txt_Number*GEOM*TEXT SET " + player.getJersey_number() + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Playing7_Single$Players$Players_Grp" + 
						"$" + row_id + "$Img_Base1*FUNCTION*imageClip*imageLoadFileName SET C:\\Videos\\KCL_2026\\Players\\" + 
						LineUp_Team.getTeamBadge() + "\\" + player.getPhoto() + "\\0000.vbn" + "\0");
				
			}
		}
	}
	
	public void populateFFTeamSub(PrintWriter print_writer,String viz_scene, Match match, Configurations config, int WhichSide, 
			KabaddiService kabaddiservice) throws InterruptedException, IOException, SAXException, ParserConfigurationException, FactoryConfigurationError
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			
			int row_id=0;
			String Cap = "";
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$select_GraphicsType"
					+ "*FUNCTION*Omo*vis_con SET 11\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side" + WhichSide + "$Select_Bottom"
					+ "*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$LeftSide$Side" + WhichSide + "$Select_LeftSide"
					+ "*FUNCTION*Omo*vis_con SET 2\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$RightSide$Side" + WhichSide + "$Select_RightSide"
					+ "*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Back_All$Main_Base_grp$Select_TLogo"
					+ "*FUNCTION*Omo*vis_con SET 0\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$LeftSide$Side" + WhichSide + "$HomeMascot"
					+ "*TEXTURE*IMAGE SET "+ mascot_left_path + LineUp_Team.getTeamBadge() + "\0");
			
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Subs_Single$Logo_Grp$RightDataAll$Img_Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + LineUp_Team.getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side" + WhichSide + "$txt_Info02"
					+ "*GEOM*TEXT SET SUBSTITUTES\0");
			
			for(int j=1;j<=7;j++) {
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Subs_Single$Line" + j + 
						"*ACTIVE SET 0\0");
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Subs_Single$Line" + j + 
						"*ACTIVE SET 0\0");
			}
			
			for(Player player : otherSquad) {
				
				row_id = row_id + 1;
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Subs_Single$Line" + row_id + 
						"*ACTIVE SET 1\0");
				
				if(player.getCaptain().equalsIgnoreCase(KabaddiUtil.CAPTAIN)) {
					Cap = " (C)";
				}else {
					Cap = "";
				}
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Subs_Single$Line" + row_id + 
						"$Img_Base01*TEXTURE*IMAGE SET " + base_path1 + match.getHomeTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Subs_Single$Line" + row_id + 
						"$Img_Text01*TEXTURE*IMAGE SET " + text_path1 + match.getHomeTeam().getTeamBadge() + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Subs_Single$Line" + row_id + 
						"$Img_Base02*TEXTURE*IMAGE SET " + base_path2 + match.getHomeTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Subs_Single$Line" + row_id + 
						"$Img_Text02*TEXTURE*IMAGE SET " + text_path2 + match.getHomeTeam().getTeamBadge() + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Subs_Single$Line" + row_id + 
						"$Img_Text01$Txt_StatHead*GEOM*TEXT SET " + player.getFull_name() + Cap + "\0");
				
				if(player.getRole() != null) {
					print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Subs_Single$Line" + row_id + 
							"$StatValueGrp$Txt_StatValue*GEOM*TEXT SET " + player.getRole().toUpperCase() + "\0");
				}else {
					print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Subs_Single$Line" + row_id + 
							"$StatValueGrp$Txt_StatValue*GEOM*TEXT SET \0");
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
			
			String Cap = "";
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$select_GraphicsType"
					+ "*FUNCTION*Omo*vis_con SET 2\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$Select_Bottom"
					+ "*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$LeftSide$Side1$Select_LeftSide"
					+ "*FUNCTION*Omo*vis_con SET 2\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$RightSide$Side1$Select_RightSide"
					+ "*FUNCTION*Omo*vis_con SET 2\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Back_All$Main_Base_grp$Select_TLogo"
					+ "*FUNCTION*Omo*vis_con SET 0\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$Select_Logo_Pos"
					+ "*FUNCTION*Omo*vis_con SET 0\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$Select_Logo_Pos$Both$LeftDataAll$Img_Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$Select_Logo_Pos$Both$RightDataAll$Img_Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + match.getAwayTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1"
					+ "$Playing7$Logo_Grp$RightDataAll*ACTIVE SET 1\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$LeftSide$Side1$HomeMascot"
					+ "*TEXTURE*IMAGE SET "+ mascot_left_path + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$RightSide$Side1$HomeMascot"
					+ "*TEXTURE*IMAGE SET "+ mascot_right_path + match.getAwayTeam().getTeamBadge() + "\0");
			
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$Logo_Grp$LeftDataAll$Img_Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$Logo_Grp$RightDataAll$Img_Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + match.getAwayTeam().getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side1$txt_Info02"
					+ "*GEOM*TEXT SET " + "SUBSTITUTES"+ "\0");
			
			for(int j=1;j<=7;j++) {
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$RightDataAll$Line" + j + 
						"*ACTIVE SET 0\0");
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$LeftDataAll$Line" + j + 
						"*ACTIVE SET 0\0");
			}
			
			for(int i=0;i<=match.getHomeSubstitutes().size()-1;i++) {
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$LeftDataAll$Line" + (i+1) + 
						"*ACTIVE SET 1\0");
				
				if(match.getHomeSubstitutes().get(i).getCaptain().equalsIgnoreCase(KabaddiUtil.CAPTAIN)) {
					Cap = " (C)";
				}else {
					Cap = "";
				}
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$LeftDataAll$Line" + (i+1) + 
						"$Img_Base01*TEXTURE*IMAGE SET " + base_path1 + match.getHomeTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$LeftDataAll$Line" + (i+1) + 
						"$Img_Text01*TEXTURE*IMAGE SET " + text_path1 + match.getHomeTeam().getTeamBadge() + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$LeftDataAll$Line" + (i+1) + 
						"$Img_Base02*TEXTURE*IMAGE SET " + base_path2 + match.getHomeTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$LeftDataAll$Line" + (i+1) + 
						"$Img_Text02*TEXTURE*IMAGE SET " + text_path2 + match.getHomeTeam().getTeamBadge() + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$LeftDataAll$Line" + (i+1) + 
						"$Img_Text01$Txt_StatHead*GEOM*TEXT SET " + match.getHomeSubstitutes().get(i).getFull_name() + Cap + "\0");
				
				if(match.getHomeSubstitutes().get(i).getRole() != null) {
					print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$LeftDataAll$Line" + (i+1) + 
							"$StatValueGrp$Txt_StatValue*GEOM*TEXT SET " + match.getHomeSubstitutes().get(i).getRole().toUpperCase() + "\0");
				}else {
					print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$LeftDataAll$Line" + (i+1) + 
							"$StatValueGrp$Txt_StatValue*GEOM*TEXT SET \0");
				}
			}
			
			for(int i=0;i<=match.getAwaySubstitutes().size()-1;i++) {
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$RightDataAll$Line" + (i+1) + 
						"*ACTIVE SET 1\0");
				
				if(match.getAwaySubstitutes().get(i).getCaptain().equalsIgnoreCase(KabaddiUtil.CAPTAIN)) {
					Cap = " (C)";
				}else {
					Cap = "";
				}
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$RightDataAll$Line" + (i+1) + 
						"$Img_Base01*TEXTURE*IMAGE SET " + base_path1 + match.getAwayTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$RightDataAll$Line" + (i+1) + 
						"$Img_Text01*TEXTURE*IMAGE SET " + text_path1 + match.getAwayTeam().getTeamBadge() + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$RightDataAll$Line" + (i+1) + 
						"$Img_Base02*TEXTURE*IMAGE SET " + base_path2 + match.getAwayTeam().getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$RightDataAll$Line" + (i+1) + 
						"$Img_Text02*TEXTURE*IMAGE SET " + text_path2 + match.getAwayTeam().getTeamBadge() + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$RightDataAll$Line" + (i+1) + 
						"$Img_Text01$Txt_StatHead*GEOM*TEXT SET " + match.getAwaySubstitutes().get(i).getFull_name() + Cap + "\0");
				
				if(match.getAwaySubstitutes().get(i).getRole() != null) {
					print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$RightDataAll$Line" + (i+1) + 
							"$StatValueGrp$Txt_StatValue*GEOM*TEXT SET " + match.getAwaySubstitutes().get(i).getRole().toUpperCase() + "\0");
				}else {
					print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side1$Playing7$RightDataAll$Line" + (i+1) + 
							"$StatValueGrp$Txt_StatValue*GEOM*TEXT SET \0");
				}
			}
		}
	}
	
	public void populateFFSquad(PrintWriter print_writer,String viz_scene, int teamId , Match match, Configurations config, int WhichSide, 
			KabaddiService kabaddiservice) {
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			
			int row_id=0;
			String Cap = "";
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$select_GraphicsType"
					+ "*FUNCTION*Omo*vis_con SET 2\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side" + WhichSide + "$Select_Bottom"
					+ "*FUNCTION*Omo*vis_con SET 3\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$LeftSide$Side" + WhichSide + "$Select_LeftSide"
					+ "*FUNCTION*Omo*vis_con SET 2\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$RightSide$Side" + WhichSide + "$Select_RightSide"
					+ "*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Back_All$Main_Base_grp$Select_TLogo"
					+ "*FUNCTION*Omo*vis_con SET 0\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Playing7$Select_Logo_Pos"
					+ "*FUNCTION*Omo*vis_con SET 1\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Playing7$Select_Logo_Pos$Single$Img_Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + LineUp_Team.getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$LeftSide$Side" + WhichSide + "$HomeMascot"
					+ "*TEXTURE*IMAGE SET "+ mascot_left_path + LineUp_Team.getTeamBadge() + "\0");
			
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Playing7$Logo_Grp$LeftDataAll$Img_Logo"
					+ "*TEXTURE*IMAGE SET "+ logo_path + LineUp_Team.getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Playing7$Logo_Grp$RightDataAll*ACTIVE SET 0\0");
			
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side" + WhichSide + "$Option4$txt_Info"
					+ "*GEOM*TEXT SET " + match.getMatchIdent() + "\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side" + WhichSide + "$Option4$txt_Info02"
					+ "*GEOM*TEXT SET STARTING 7 & SUBSTITUTES\0");
			
//			if(kabaddiservice.getStaffs().size() > 0) {
//				for(Staff st : kabaddiservice.getStaffs()) {
//					if(st.getClubId() == LineUp_Team.getTeamId()) {
//						print_writer.println("-1 RENDERER*TREE*$Main$BottomHeader_Grp$Side0" + WhichSide + "$Info_Grp$Txt"
//								+ "*GEOM*TEXT SET " + st.getRole() + ": " + st.getName() + "\0");
//					}
//				}
//			}
			
			for(int j=1;j<=7;j++) {
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Playing7$RightDataAll$Line" + j + 
						"*ACTIVE SET 0\0");
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Playing7$LeftDataAll$Line" + j + 
						"*ACTIVE SET 0\0");
			}
			
			for(Player player : Playing_Seven) {
				 
				row_id = row_id + 1;
				
				if(player.getCaptain().equalsIgnoreCase(KabaddiUtil.CAPTAIN)) {
					Cap = " (C)";
				}else {
					Cap = "";
				}
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Playing7$LeftDataAll$Line" + row_id + 
						"*ACTIVE SET 1\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Playing7$LeftDataAll$Line" + row_id + 
						"$Img_Base01*TEXTURE*IMAGE SET " + base_path1 + LineUp_Team.getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Playing7$LeftDataAll$Line" + row_id + 
						"$Img_Text01*TEXTURE*IMAGE SET " + text_path1 + LineUp_Team.getTeamBadge() + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Playing7$LeftDataAll$Line" + row_id + 
						"$Img_Base02*TEXTURE*IMAGE SET " + base_path2 + LineUp_Team.getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Playing7$LeftDataAll$Line" + row_id + 
						"$Img_Text02*TEXTURE*IMAGE SET " + text_path2 + LineUp_Team.getTeamBadge() + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Playing7$LeftDataAll$Line" + row_id + 
						"$Img_Text01$Txt_StatHead*GEOM*TEXT SET " + player.getFull_name() + Cap + "\0");
				
				if(player.getRole() != null) {
					print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Playing7$LeftDataAll$Line" + row_id + 
							"$StatValueGrp$Txt_StatValue*GEOM*TEXT SET " + player.getRole().toUpperCase() + "\0");
				}else {
					print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Playing7$LeftDataAll$Line" + row_id + 
							"$StatValueGrp$Txt_StatValue*GEOM*TEXT SET \0");
				}
			}
			
			row_id = 0;
			
			for(Player player : otherSquad) {
				
				row_id = row_id + 1;
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Playing7$RightDataAll$Line" + row_id + 
						"*ACTIVE SET 1\0");
				
				if(player.getCaptain().equalsIgnoreCase(KabaddiUtil.CAPTAIN)) {
					Cap = " (C)";
				}else {
					Cap = "";
				}
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Playing7$RightDataAll$Line" + row_id + 
						"$Img_Base01*TEXTURE*IMAGE SET " + base_path1 + LineUp_Team.getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Playing7$RightDataAll$Line" + row_id + 
						"$Img_Text01*TEXTURE*IMAGE SET " + text_path1 + LineUp_Team.getTeamBadge() + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Playing7$RightDataAll$Line" + row_id + 
						"$Img_Base02*TEXTURE*IMAGE SET " + base_path2 + LineUp_Team.getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Playing7$RightDataAll$Line" + row_id + 
						"$Img_Text02*TEXTURE*IMAGE SET " + text_path2 + LineUp_Team.getTeamBadge() + "\0");
				
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Playing7$RightDataAll$Line" + row_id + 
						"$Img_Text01$Txt_StatHead*GEOM*TEXT SET " + player.getFull_name() + Cap + "\0");
				
				if(player.getRole() != null) {
					print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Playing7$RightDataAll$Line" + row_id + 
							"$StatValueGrp$Txt_StatValue*GEOM*TEXT SET " + player.getRole().toUpperCase() + "\0");
				}else {
					print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Playing7$RightDataAll$Line" + row_id + 
							"$StatValueGrp$Txt_StatValue*GEOM*TEXT SET \0");
				}
			}
		}
	}
	
	public void populateFFSquadMain(PrintWriter print_writer,String viz_scene, int teamId , Match match, Configurations config, int WhichSide, 
			KabaddiService kabaddiservice) {
		if (match == null) {
			this.status = "ERROR: Match is null";
		}else {
			
			String Badge = "";
		
			print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$select_GraphicsType"
					+ "*FUNCTION*Omo*vis_con SET 7\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side" + WhichSide + "$Select_Bottom"
					+ "*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$LeftSide$Side" + WhichSide + "$Select_LeftSide"
					+ "*FUNCTION*Omo*vis_con SET 2\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$RightSide$Side" + WhichSide + "$Select_RightSide"
					+ "*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*TREE*$Main$Back_All$Main_Base_grp$Select_TLogo"
					+ "*FUNCTION*Omo*vis_con SET 1\0");
			
			for(int i=1; i<= 5; i++) {
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide +
			            "$Squad$Top$Line" + i + "*ACTIVE SET 0\0");
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide +
			            "$Squad$Middle$Line" + i + "*ACTIVE SET 0\0");
				print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide +
			            "$Squad$Bottom$Line" + i + "*ACTIVE SET 0\0");
			}
			
			List<Player> all = new ArrayList<>();

			for (Player pl : kabaddiservice.getAllPlayer()) {
			    if (pl.getTeamId() == teamId && pl.getSquad() == true) {
			        all.add(pl);
			    }
			}
			
			int captainId = -1;
			for (Team tm : kabaddiservice.getTeams()) {
			    if (tm.getTeamId() == teamId) {
			    	Badge = tm.getTeamBadge();
			        captainId = tm.getCaptain();   // assuming this returns playerId
			        print_writer.println("-1 RENDERER*TREE*$Main$Main$Bottom_Info$Side" + WhichSide + "$txt_Info02"
							+ "*GEOM*TEXT SET " + tm.getTeamName1() + " SQUAD"+ "\0");
			        break;
			    }
			}
			
			Player captain = null;
			for (Player p : all) {
			    if (p.getPlayerId() == captainId) {
			        captain = p;
			        break;
			    }
			}
			
			// Remove captain from list
			if(captain != null) {
			    all.remove(captain);
			}
			
			List<Player> top = new ArrayList<>();
			List<Player> middle = new ArrayList<>();
			List<Player> bottom = new ArrayList<>();

			for(int i = 0; i < all.size(); i++) {
			    if(i < 5) top.add(all.get(i));
			    else if(i < 10) middle.add(all.get(i));
			    else bottom.add(all.get(i));
			}

			if(captain != null) {
			    if(captain.getSurname() != null) {
			        print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide +
			            "$Squad$Right$Txt_FirstName*GEOM*TEXT SET " + captain.getFirstname() + "\0");
			        print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide +
			            "$Squad$Right$Txt_LastName*GEOM*TEXT SET " + captain.getSurname() + "\0");
			    } else {
			        print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide +
			            "$Squad$Right$Txt_FirstName*GEOM*TEXT SET \0");
			        print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide +
			            "$Squad$Right$Txt_LastName*GEOM*TEXT SET " + captain.getFirstname() + "\0");
			    }
			    
			    print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Squad$Right"
			    		+ "$Select_Captain*FUNCTION*Omo*vis_con SET 1\0");
			    
			    print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Squad$Right"
			    		+ "$Data_All$Img_Base01*TEXTURE*IMAGE SET " + base_path1 + Badge + "\0");
			    print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Squad$Right"
			    		+ "$Data_All$Img_Base02*TEXTURE*IMAGE SET " + base_path2 + Badge + "\0");
			    print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Squad$Right"
			    		+ "$Data_All$Img_Text02*TEXTURE*IMAGE SET " + text_path2 + Badge + "\0");
			    
			    if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
			    	print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Squad$Right"
				    		+ "$Data_All$Img_Player*TEXTURE*IMAGE SET " + 
				    		photo_path + Badge + CENTRE_512 + captain.getPhoto() + KabaddiUtil.PNG_EXTENSION + "\0");
				} else {
					print_writer.println("-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Squad$Right"
				    		+ "$Data_All$Img_Player*TEXTURE*IMAGE SET " + 
				    		"\\\\" + config.getIpAddress() + local_photo_path + Badge + CENTRE_512 + captain.getPhoto() + 
							KabaddiUtil.PNG_EXTENSION + "\0");
				}
			}

			print_writer.println("-1 RENDERER*TREE*$Main$Main$Front$LeftSide$Side" + WhichSide + "$HomeMascot"
					+ "*TEXTURE*IMAGE SET "+ mascot_left_path + Badge + "\0");
			
			String BASE = "-1 RENDERER*TREE*$Main$Main$AllGraphics$Side" + WhichSide + "$Squad";

			int line = 1;
			for(Player p : top) {
			    writePlayerName(print_writer, BASE, WhichSide, "Top", line++, p,config,Badge);
			}

			line = 1;
			for(Player p : middle) {
			    writePlayerName(print_writer, BASE, WhichSide, "Middle", line++, p,config,Badge);
			}

			line = 1;
			for(Player p : bottom) {
			    writePlayerName(print_writer, BASE, WhichSide, "Bottom", line++, p,config,Badge);
			}

		}
	}
	
	private void writePlayerName(PrintWriter pw, String basePath, int side, String block, int line, Player p,
			Configurations config, String Badge) {
	    if(p.getSurname() != null) {
	        pw.println(basePath + "$" + block + "$Line" + line + "$Txt_FirstName*GEOM*TEXT SET " + p.getTicker_name() + "\0");
	        pw.println(basePath + "$" + block + "$Line" + line + "$Txt_LastName*GEOM*TEXT SET \0");
	    } else {
	        pw.println(basePath + "$" + block + "$Line" + line + "$Txt_FirstName*GEOM*TEXT SET " + p.getTicker_name() + "\0");
	        pw.println(basePath + "$" + block + "$Line" + line + "$Txt_LastName*GEOM*TEXT SET \0");
	    }
	    
	    pw.println(basePath + "$" + block + "$Line" + line + "$Select_Captain*FUNCTION*Omo*vis_con SET 0\0");
	    pw.println(basePath + "$" + block + "$Line" + line + "$Data_All$Player_Grp$Img_Base01*TEXTURE*IMAGE SET " + 
	    		base_path1 + Badge + "\0");
	    pw.println(basePath + "$" + block + "$Line" + line + "$Data_All$StatValueGrp$Img_Base02*TEXTURE*IMAGE SET " + 
	    		base_path2 + Badge + "\0");
	    pw.println(basePath + "$" + block + "$Line" + line + "$Data_All$StatValueGrp$Img_Text02*TEXTURE*IMAGE SET " + 
	    		text_path2 + Badge + "\0");
	    
	    if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
	    	pw.println(basePath + "$" + block + "$Line" + line + "$Data_All$Player_Grp$Img_Player*TEXTURE*IMAGE SET " + 
	    			photo_path + Badge + CENTRE_512 + p.getPhoto() + KabaddiUtil.PNG_EXTENSION + "\0");
		} else {
			pw.println(basePath + "$" + block + "$Line" + line + "$Data_All$Player_Grp$Img_Player*TEXTURE*IMAGE SET " + 
					"\\\\" + config.getIpAddress() + local_photo_path + Badge + CENTRE_512 + p.getPhoto() + 
					KabaddiUtil.PNG_EXTENSION + "\0");
		}
	    
	    pw.println(basePath + "$" + block + "$Line" + line + "*ACTIVE SET 1\0");
	    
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
				if (!new File("\\\\" + config.getIpAddress() + "\\c\\Images\\KCL\\KPI\\"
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
	
	@SuppressWarnings("unused")
	private void populateLastFiveRaids(PrintWriter print_writer, Integer playerApiId,String Photo, List<Player> players, Match match, String session_selected_broadcaster, 
			KabaddiService kabaddiService, Configurations config,int which_side) {
		if (match == null) {
			this.status = "ERROR: Match is null";
		} else {
			
			Player Player = players.stream().filter(py->py.getPlayerAPIId().equals(Integer.toString(playerApiId))).findAny().orElse(null);
			Team team = kabaddiService.getTeams().stream().filter(tm -> tm.getTeamId() == Player.getTeamId()).findAny().orElse(null);
			
			List<PlayByRaids> Raids = new ArrayList<PlayByRaids>();
			Raids = KabaddiFunctions.LastFiveRaids(playerApiId, match.getApi_Match().getPlayByRaids());
			
			if(scorebug.isScorebug_on_screen()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$ShiftX_ForInfobar*TRANSFORMATION*POSITION*X SET 129.0\0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$ShiftX_ForInfobar*TRANSFORMATION*POSITION*X SET 0.0\0");
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$select_Graphics*FUNCTION*Omo*vis_con SET 2\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$MainBaseGrp$Side" + which_side + "$img_base1*TEXTURE*IMAGE SET " + base_path1 + team.getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$Last_5Matches$Data_Grp$Name_Grp$img_Text1*TEXTURE*IMAGE SET " 
					+ text_path1 + team.getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Header$Side" + which_side + "$select_SubHeaderStyle*FUNCTION*Omo*vis_con SET 1\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$$gfx_LowerThird$All_Graphics$Header$Side" + which_side + "$WithImage$txt_SubHead*GEOM*TEXT SET " + "TONIGHT" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$$gfx_LowerThird$All_Graphics$Header$Side" + which_side + "$WithImage$txt_Head*GEOM*TEXT SET " + "LAST FIVE RAIDS" + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$Last_5Matches$Data_Grp$Name_Grp$txt_Name"
					+ "*GEOM*TEXT SET " + Player.getFull_name() + "\0");
			
			switch (Photo.toUpperCase()) {
			case "WITH_PHOTO":
				if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$Last_5Matches$PlayerImage$Team1$"
							+ "img_Player*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() + SMALL_512 + Player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				} else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$Last_5Matches$PlayerImage$Team1$"
							+ "img_Player*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + "\\\\" + local_photo_path + team.getTeamBadge().toUpperCase() + SMALL_512 
							+ Player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				}
				break;
			case "WITHOUT_PHOTO":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$Last_5Matches$PlayerImage$Team1$img_Player"
						+ "*TEXTURE*IMAGE SET " + mascot_infobar_left_path + team.getTeamBadge() + " \0");
				break;
			}
		
			int points =0;
			
			if(Raids!=null) {
				if(Raids.size()<5) {
					for(int i=1;i<= Raids.size();i++) {
						// success
						if(Raids.get(i-1).getRaid_outcome_id()==1) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side +"$Last_5Matches$Data_Grp$Stats_Grp$" + i 
									+ "$select_Status*FUNCTION*Omo*vis_con SET 1\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$Last_5Matches$Data_Grp$Stats_Grp$" + i 
									+ "$Win$txt_StatValue*GEOM*TEXT SET " + Raids.get(i-1).getTeam().get(0).getPoints().getRaid_points().get(0).getTotalRaidPoints() + " \0");
						}// Empty Raid
						else if(Raids.get(i-1).getRaid_outcome_id()==2) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side +"$Last_5Matches$Data_Grp$Stats_Grp$" + i 
									+ "$select_Status*FUNCTION*Omo*vis_con SET 1\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$Last_5Matches$Data_Grp$Stats_Grp$" + i 
									+ "$Win$txt_StatValue*GEOM*TEXT SET 0\0");
						}// UnSuccess
						else if(Raids.get(i-1).getRaid_outcome_id()==3) {
							if(Raids.get(i-1).getTeam().get(0).getPoints().getRaid_points().get(0).getTotalRaidPoints()>0) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$Last_5Matches$Data_Grp$Stats_Grp$" + i 
										+ "$Lost$txt_StatValue*GEOM*TEXT SET " + Raids.get(i-1).getTeam().get(0).getPoints().getRaid_points().get(0).getTotalRaidPoints() + " \0");
							}else {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$Last_5Matches$Data_Grp$Stats_Grp$" + i 
										+ "$Lost$txt_StatValue*GEOM*TEXT SET X\0");
							}
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side +"$Last_5Matches$Data_Grp$Stats_Grp$" + i 
									+ "$select_Status*FUNCTION*Omo*vis_con SET 2\0");
						}
						points += Raids.get(i-1).getTeam().get(0).getTotal_points();
					}
					for(int i=Raids.size()+1;i<=5;i++) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side +"$Last_5Matches$Data_Grp$Stats_Grp$" + i 
								+ "$select_Status*FUNCTION*Omo*vis_con SET 0\0");
					}
				}else {
					for(int i=1;i<=5;i++) {
						// success
						if(Raids.get(i-1).getRaid_outcome_id()==1) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side +"$Last_5Matches$Data_Grp$Stats_Grp$" + i 
									+ "$select_Status*FUNCTION*Omo*vis_con SET 1\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$Last_5Matches$Data_Grp$Stats_Grp$" + i 
									+ "$Win$txt_StatValue*GEOM*TEXT SET " + Raids.get(i-1).getTeam().get(0).getPoints().getRaid_points().get(0).getTotalRaidPoints() + " \0");
						}// Empty Raid
						else if(Raids.get(i-1).getRaid_outcome_id()==2) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side +"$Last_5Matches$Data_Grp$Stats_Grp$" + i 
									+ "$select_Status*FUNCTION*Omo*vis_con SET 1\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$Last_5Matches$Data_Grp$Stats_Grp$" + i 
									+ "$Win$txt_StatValue*GEOM*TEXT SET 0\0");
						}// UnSuccess
						else if(Raids.get(i-1).getRaid_outcome_id()==3) {
							if(Raids.get(i-1).getTeam().get(0).getPoints().getRaid_points().get(0).getTotalRaidPoints()>0) {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$Last_5Matches$Data_Grp$Stats_Grp$" + i 
										+ "$Lost$txt_StatValue*GEOM*TEXT SET " + Raids.get(i-1).getTeam().get(0).getPoints().getRaid_points().get(0).getTotalRaidPoints() + " \0");
							}else {
								print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$Last_5Matches$Data_Grp$Stats_Grp$" + i 
										+ "$Lost$txt_StatValue*GEOM*TEXT SET X\0");
							}
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side +"$Last_5Matches$Data_Grp$Stats_Grp$" + i 
									+ "$select_Status*FUNCTION*Omo*vis_con SET 2\0");
						}
						points += Raids.get(i-1).getTeam().get(0).getPoints().getRaid_points().get(0).getTotalRaidPoints();
					}
				}
//				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Last_5_raids$Subline$Data$Side" +whichSide +"$Total_Ponts$txt_Value*GEOM*TEXT SET "+points+" \0");
//				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Lt_Last_5_raids$Subline$Data$Side" + whichSide +"$Total_Ponts$txt_Stat*GEOM*TEXT SET "+"PTS"+" \0");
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
			
			if(scorebug.isScorebug_on_screen()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$ShiftX_ForInfobar*TRANSFORMATION*POSITION*X SET 60.0\0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$ShiftX_ForInfobar*TRANSFORMATION*POSITION*X SET 0.0\0");
			}
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$Cards$Side" + whichSide + "$select_Cards*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$MainBaseGrp$Side" + whichSide + "$img_base1*TEXTURE*IMAGE SET " + base_path1 
					+ team.get(st.getClubId() - 1).getTeamBadge() + " \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$Name_Grp$img_Text1*TEXTURE*IMAGE SET " 
					+ text_path1 + team.get(st.getClubId() - 1).getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$Role_Grp$img_Text1*TEXTURE*IMAGE SET " 
					+ text_path1 + team.get(st.getClubId() - 1).getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$PlayerImage$Image$img_Player*TEXTURE*IMAGE SET " 
					+ mascot_infobar_left_path + team.get(st.getClubId() - 1).getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$LogoGrp$Side" + whichSide + "$img_Logo*TEXTURE*IMAGE SET " 
					+ logo_path + team.get(st.getClubId() - 1).getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$LogoGrp$Side" + whichSide + "$select_Logo*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Header$Side" + whichSide + "$select_SubHeaderStyle*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$PlayerImage$select_Image*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$select_Role*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$Name_Grp$select_NamePosition*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$Role_Grp$select_NamePosition*FUNCTION*Omo*vis_con SET 1\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Header$Side" + whichSide + "$WithoutImage$txt_SubHead*GEOM*TEXT SET \0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$Name_Grp$WithImage$txt_Name*GEOM*TEXT SET " + 
					st.getName() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$Role_Grp$WithImage$txt_Role*GEOM*TEXT SET " + 
					st.getRole().toUpperCase() + " - " + team.get(st.getClubId() - 1).getTeamName1().toUpperCase() + "\0");

			switch(cardType.toUpperCase()){
			case "NONE":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$Cards$Side" + whichSide + "$select_Cards*FUNCTION*Omo*vis_con SET " + "0" + "\0");
				break;
			case "YELLOW":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$Cards$Side" + whichSide + "$select_Cards*FUNCTION*Omo*vis_con SET " + "2" + "\0");
				break;
			case "RED":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$Cards$Side" + whichSide + "$select_Cards*FUNCTION*Omo*vis_con SET " + "3" + "\0");
				break;
			case "GREEN":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$Cards$Side" + whichSide + "$select_Cards*FUNCTION*Omo*vis_con SET " + "1" + "\0");
				break;
			}	
		}
	}
	
	public void populateSub(PrintWriter print_writer, int OutPlayer, int InPlayer, Match match, String selectedbroadcaster,KabaddiService kabaddiservice,
			int whichSide,Configurations config) throws InterruptedException, IOException
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		} else {
			
			Player player = kabaddiservice.getAllPlayer().stream().filter(plyrs -> plyrs.getPlayerId() == InPlayer).findAny().orElse(null);
			Player plyr = kabaddiservice.getAllPlayer().stream().filter(plyrs -> plyrs.getPlayerId() == OutPlayer).findAny().orElse(null);
			Team team = kabaddiservice.getTeams().stream().filter(tms -> tms.getTeamId() == player.getTeamId()).findAny().orElse(null);
			
			if(scorebug.isScorebug_on_screen()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Substitutes$All_Graphics$ShiftX_ForInfobar*TRANSFORMATION*POSITION*X SET 60.0\0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Substitutes$All_Graphics$ShiftX_ForInfobar*TRANSFORMATION*POSITION*X SET 0.0\0");
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Substitutes$All_Graphics$Header$Side1$txt_SubHead*GEOM*TEXT SET SUBSTITUTES\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Substitutes$All_Graphics$Main$AllGraphics$Side1$Data_Grp$img_Text1*TEXTURE*IMAGE SET " + text_path1 + team.getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Substitutes$All_Graphics$Main$AllGraphics$Side2$Data_Grp$img_Text1*TEXTURE*IMAGE SET " + text_path1 + team.getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Substitutes$All_Graphics$Main$MainBaseGrp$Side1$img_base1*TEXTURE*IMAGE SET " + base_path1 + team.getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Substitutes$All_Graphics$LogoGrp$Side1$select_Logo*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Substitutes$All_Graphics$LogoGrp$Side1$img_Logo*TEXTURE*IMAGE SET " + logo_path + team.getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Substitutes$All_Graphics$Main$AllGraphics$Side1$Data_Grp$Player1$txt_Name*GEOM*TEXT SET " + plyr.getFull_name() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Substitutes$All_Graphics$Main$AllGraphics$Side1$Data_Grp$Player1$select_Arrow*FUNCTION*Omo*vis_con SET 0\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Substitutes$All_Graphics$Main$AllGraphics$Side1$Data_Grp$Player2$txt_Role*GEOM*TEXT SET " + player.getFull_name() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Substitutes$All_Graphics$Main$AllGraphics$Side1$Data_Grp$Player2$select_Arrow*FUNCTION*Omo*vis_con SET 1\0");
			
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Substitutes$All_Graphics$Header$Side2$txt_SubHead*GEOM*TEXT SET SUBSTITUTES\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Substitutes$All_Graphics$Main$MainBaseGrp$Side2$img_base1*TEXTURE*IMAGE SET " + base_path1 + team.getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Substitutes$All_Graphics$LogoGrp$Side2$select_Logo*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Substitutes$All_Graphics$LogoGrp$Side2$img_Logo*TEXTURE*IMAGE SET " + logo_path + team.getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Substitutes$All_Graphics$Main$AllGraphics$Side2$Data_Grp$Player1$txt_Name*GEOM*TEXT SET " + player.getFull_name() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Substitutes$All_Graphics$Main$AllGraphics$Side2$Data_Grp$Player1$select_Arrow*FUNCTION*Omo*vis_con SET 1\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Substitutes$All_Graphics$Main$AllGraphics$Side2$Data_Grp$Player2$txt_Role*GEOM*TEXT SET " + plyr.getFull_name() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Substitutes$All_Graphics$Main$AllGraphics$Side2$Data_Grp$Player2$select_Arrow*FUNCTION*Omo*vis_con SET 0\0");

		}
	}
	public void populateSubBug(PrintWriter print_writer, int OutPlayer, int InPlayer, String Photo, Match match, String selectedbroadcaster,KabaddiService kabaddiservice,
			int whichSide,Configurations config) throws InterruptedException, IOException
	{
		if (match == null) {
			this.status = "ERROR: Match is null";
		} else {
			
			Player player = kabaddiservice.getAllPlayer().stream().filter(plyrs -> plyrs.getPlayerId() == InPlayer).findAny().orElse(null);
			Player plyr = kabaddiservice.getAllPlayer().stream().filter(plyrs -> plyrs.getPlayerId() == OutPlayer).findAny().orElse(null);
			Team team = kabaddiservice.getTeams().stream().filter(tms -> tms.getTeamId() == player.getTeamId()).findAny().orElse(null);
			
			if(team.getTeamId() == match.getHomeTeamId()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team1*ACTIVE SET 1\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team2*ACTIVE SET 0\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team1$NameAll$Band$MainBaseGrp$img_base1*TEXTURE*IMAGE SET " 
						+ base_path1 + team.getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team1$Logo$img_Logo*TEXTURE*IMAGE SET " 
						+ logo_path + team.getTeamBadge() + "\0");
				
				if(Photo.equalsIgnoreCase("WITH_PHOTO")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team1$Logo$img_Logo*ACTIVE SET 1\0");
					if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team1$Image$Side1$img_Player*TEXTURE*IMAGE SET " + photo_path + team.getTeamBadge() + LEFT_1024 
								+ plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
					} else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team1$Image$Side1$img_Player*TEXTURE*IMAGE SET " + "\\\\" + config.getIpAddress() + local_photo_path 
								+ team.getTeamBadge().toUpperCase() + LEFT_1024 + plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
					}
				}else if(Photo.equalsIgnoreCase("WITHOUT_PHOTO")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team1$Logo$img_Logo*ACTIVE SET 0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team1$Image$Side1$img_Player*TEXTURE*IMAGE SET " 
							+ mascot_left_path + team.getTeamBadge() + " \0");
				}
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team1$NameAll$Band$AllGraphics$Side1$img_Text1*TEXTURE*IMAGE SET " + text_path1 + team.getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team1$NameAll$Band$AllGraphics$Side1$img_Text1$txt_Name*GEOM*TEXT SET " + plyr.getFull_name() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team1$Image$Side1$JersyNumber$txt_JersyNumberOutline*GEOM*TEXT SET " + plyr.getJersey_number() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team1$Image$Side1$JersyNumber$txt_JersyNumber*GEOM*TEXT SET " + plyr.getJersey_number() + "\0");
//------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------				
				
				if(Photo.equalsIgnoreCase("WITH_PHOTO")) {
					if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team1$Image$Side2$img_Player*TEXTURE*IMAGE SET " 
								+ photo_path + team.getTeamBadge() + LEFT_1024 + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
					} else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team1$Image$Side2$img_Player*TEXTURE*IMAGE SET " 
								+ "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge().toUpperCase() + LEFT_1024 + player.getPhoto() 
								+ KabaddiUtil.PNG_EXTENSION + " \0");
					}
				}else if(Photo.equalsIgnoreCase("WITHOUT_PHOTO")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team1$Image$Side2$img_Player*TEXTURE*IMAGE SET " 
							+ mascot_left_path + team.getTeamBadge() + " \0");
				}
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team1$NameAll$Band$AllGraphics$Side2$img_Text1*TEXTURE*IMAGE SET " + text_path1 + team.getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team1$NameAll$Band$AllGraphics$Side2$img_Text1$txt_Name*GEOM*TEXT SET " + player.getFull_name() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team1$Image$Side2$JersyNumber$txt_JersyNumberOutline*GEOM*TEXT SET " + player.getJersey_number() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team1$Image$Side2$JersyNumber$txt_JersyNumber*GEOM*TEXT SET " + player.getJersey_number() + "\0");
				
			}
			else if(team.getTeamId() == match.getAwayTeamId()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team1*ACTIVE SET 0\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team2*ACTIVE SET 1\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team2$NameAll$Band$MainBaseGrp$img_base1*TEXTURE*IMAGE SET " + base_path1 + team.getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team2$Logo$img_Logo*TEXTURE*IMAGE SET " 
						+ logo_path + team.getTeamBadge() + "\0");
				
				if(Photo.equalsIgnoreCase("WITH_PHOTO")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team2$Logo$img_Logo*ACTIVE SET 1\0");
					if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team2$Image$Side1$img_Player*TEXTURE*IMAGE SET " 
								+ photo_path + team.getTeamBadge() + LEFT_1024 + plyr.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
					} else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team2$Image$Side1$img_Player*TEXTURE*IMAGE SET " 
								+ "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge().toUpperCase() + LEFT_1024 + plyr.getPhoto() 
								+ KabaddiUtil.PNG_EXTENSION + " \0");
					}
				}else if(Photo.equalsIgnoreCase("WITHOUT_PHOTO")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team2$Logo$img_Logo*ACTIVE SET 0\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team2$Image$Side1$img_Player*TEXTURE*IMAGE SET " 
							+ mascot_left_path + team.getTeamBadge() + " \0");
				}
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team2$NameAll$Band$AllGraphics$Side1$img_Text1*TEXTURE*IMAGE SET " + text_path1 + team.getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team2$NameAll$Band$AllGraphics$Side1$img_Text1$txt_Name*GEOM*TEXT SET " + plyr.getFull_name() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team2$Image$Side1$JersyNumber$txt_JersyNumberOutline*GEOM*TEXT SET " + plyr.getJersey_number() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team2$Image$Side1$JersyNumber$txt_JersyNumber*GEOM*TEXT SET " + plyr.getJersey_number() + "\0");
//------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------				
				
				if(Photo.equalsIgnoreCase("WITH_PHOTO")) {
					if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team2$Image$Side2$img_Player*TEXTURE*IMAGE SET " 
								+ photo_path + team.getTeamBadge() + LEFT_1024 + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
					} else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team2$Image$Side2$img_Player*TEXTURE*IMAGE SET " 
								+ "\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge().toUpperCase() + LEFT_1024 + player.getPhoto() 
								+ KabaddiUtil.PNG_EXTENSION + " \0");
					}
				}else if(Photo.equalsIgnoreCase("WITHOUT_PHOTO")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team2$Image$Side2$img_Player*TEXTURE*IMAGE SET " 
							+ mascot_left_path + team.getTeamBadge() + " \0");
				}
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team2$NameAll$Band$AllGraphics$Side2$img_Text1*TEXTURE*IMAGE SET " + text_path1 + team.getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team2$NameAll$Band$AllGraphics$Side2$img_Text1$txt_Name*GEOM*TEXT SET " + player.getFull_name() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team2$Image$Side2$JersyNumber$txt_JersyNumberOutline*GEOM*TEXT SET " + player.getJersey_number() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SubstitutesBug$All$select_Team$Team2$Image$Side2$JersyNumber$txt_JersyNumber*GEOM*TEXT SET " + player.getJersey_number() + "\0");
				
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
			
			if(scorebug.isScorebug_on_screen()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$ShiftX_ForInfobar*TRANSFORMATION*POSITION*X SET 60.0\0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$ShiftX_ForInfobar*TRANSFORMATION*POSITION*X SET 0.0\0");
			}
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$Cards$Side" + whichSide + "$select_Cards*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$MainBaseGrp$Side" + whichSide + "$img_base1*TEXTURE*IMAGE SET " + base_path1 + team.getTeamBadge() + " \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$Name_Grp$img_Text1*TEXTURE*IMAGE SET " 
					+ text_path1 + team.getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$Role_Grp$img_Text1*TEXTURE*IMAGE SET " 
					+ text_path1 + team.getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Header$Side" + whichSide + "$select_SubHeaderStyle*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$select_Role*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$PlayerImage$select_Image*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$Name_Grp$select_NamePosition*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$Role_Grp$select_NamePosition*FUNCTION*Omo*vis_con SET 1\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Header$Side" + whichSide + "$WithImage$txt_SubHead*GEOM*TEXT SET \0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$Name_Grp$WithImage$txt_Name*GEOM*TEXT SET " + 
					player.getFull_name() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$Role_Grp$WithImage$txt_Role*GEOM*TEXT SET " + 
					(player.getRole() != null ? player.getRole().toUpperCase() : "") + "\0");
			
			switch (Photo.toUpperCase()) {
			case "WITH_PHOTO":
				if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$PlayerImage$Image$img_Player*TEXTURE*IMAGE SET " + 
							photo_path + team.getTeamBadge() + SMALL_512 + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				} else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$PlayerImage$Image$img_Player*TEXTURE*IMAGE SET " + 
							"\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge().toUpperCase() + SMALL_512 + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				}
				break;
			case "WITHOUT_PHOTO":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$PlayerImage$Image$img_Player*TEXTURE*IMAGE SET " 
						+ mascot_infobar_left_path + team.getTeamBadge() + "\0");
				break;
			}

			switch(cardType.toUpperCase()){
			case "YELLOW":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$Cards$Side" + whichSide + "$select_Cards*FUNCTION*Omo*vis_con SET " + "2" + "\0");
				TimeUnit.MILLISECONDS.sleep(l);
				break;
			case "RED":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$Cards$Side" + whichSide + "$select_Cards*FUNCTION*Omo*vis_con SET " + "3" + "\0");
				TimeUnit.MILLISECONDS.sleep(l);
				break;
			case "GREEN":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$Cards$Side" + whichSide + "$select_Cards*FUNCTION*Omo*vis_con SET " + "1" + "\0");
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
		
			if(scorebug.isScorebug_on_screen()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$ShiftX_ForInfobar*TRANSFORMATION*POSITION*X SET 60.0\0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$ShiftX_ForInfobar*TRANSFORMATION*POSITION*X SET 0.0\0");
			}
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$Cards$Side" + whichSide + "$select_Cards*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Header$Side" + whichSide + "$select_SubHeaderStyle*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$select_Role*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$PlayerImage$select_Image*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$Name_Grp$select_NamePosition*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$Role_Grp$select_NamePosition*FUNCTION*Omo*vis_con SET 1\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Header$Side" + whichSide + "$WithImage$txt_SubHead*GEOM*TEXT SET \0");
			
			if(ns.getSponsor() != null) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$MainBaseGrp$Side" + whichSide + "$img_base1*TEXTURE*IMAGE SET " + base_path1 + ns.getSponsor() + " \0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$Name_Grp$img_Text1*TEXTURE*IMAGE SET " + text_path1 + ns.getSponsor() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$Role_Grp$img_Text1*TEXTURE*IMAGE SET " + text_path1 + ns.getSponsor() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$PlayerImage$Image$img_Player*TEXTURE*IMAGE SET " + mascot_infobar_left_path + ns.getSponsor() + "\0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$MainBaseGrp$Side" + whichSide + "$img_base1*TEXTURE*IMAGE SET " + base_path1 + "TLogo" + " \0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$Name_Grp$img_Text1*TEXTURE*IMAGE SET " + text_path1 + "TLogo" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$Role_Grp$img_Text1*TEXTURE*IMAGE SET " + text_path1 + "TLogo" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$PlayerImage$Image$img_Player*TEXTURE*IMAGE SET " + logo_path + "TLogo" + "\0");
			}
			
			if(ns.getFirstname() == null) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$Name_Grp$WithImage$txt_Name*GEOM*TEXT SET " + 
						ns.getSurname().toUpperCase() + "\0");
				TimeUnit.MILLISECONDS.sleep(l);
			}else if(ns.getSurname() == null) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$Name_Grp$WithImage$txt_Name*GEOM*TEXT SET " + 
						ns.getFirstname().toUpperCase() + "\0");
				TimeUnit.MILLISECONDS.sleep(l);
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$Name_Grp$WithImage$txt_Name*GEOM*TEXT SET " + 
						ns.getFirstname().toUpperCase() + " " + ns.getSurname().toUpperCase() + "\0");
				TimeUnit.MILLISECONDS.sleep(l);
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$Role_Grp$WithImage$txt_Role*GEOM*TEXT SET " + 
					(ns.getSubLine() != null ? ns.getSubLine().toUpperCase() : "") + "\0");

			TimeUnit.MILLISECONDS.sleep(4);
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
			
			if(scorebug.isScorebug_on_screen()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$ShiftX_ForInfobar*TRANSFORMATION*POSITION*X SET 60.0\0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$ShiftX_ForInfobar*TRANSFORMATION*POSITION*X SET 0.0\0");
			}
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$Cards$Side" + whichSide + "$select_Cards*FUNCTION*Omo*vis_con SET " + "0" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$MainBaseGrp$Side" + whichSide + "$img_base1*TEXTURE*IMAGE SET " + base_path1 + team.getTeamBadge() + " \0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$Name_Grp$img_Text1*TEXTURE*IMAGE SET " 
					+ text_path1 + team.getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$Role_Grp$img_Text1*TEXTURE*IMAGE SET " 
					+ text_path1 + team.getTeamBadge() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Header$Side" + whichSide + "$select_SubHeaderStyle*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Header$Side" + whichSide + "$select_SubHeaderStyle*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$PlayerImage$select_Image*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$Name_Grp$select_NamePosition*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$Role_Grp$select_NamePosition*FUNCTION*Omo*vis_con SET 1\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Header$Side" + whichSide + "$WithImage$txt_SubHead*GEOM*TEXT SET \0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$Name_Grp$WithImage$txt_Name*GEOM*TEXT SET " + 
					player.getFull_name() + "\0");
			
			switch (Photo.toUpperCase()) {
			case "WITH_PHOTO":
				if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$PlayerImage$Image$img_Player*TEXTURE*IMAGE SET " + 
							photo_path + team.getTeamBadge() + SMALL_512 + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				} else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$PlayerImage$Image$img_Player*TEXTURE*IMAGE SET " + 
							"\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge().toUpperCase() + SMALL_512 + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				}
				break;
			case "WITHOUT_PHOTO":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$PlayerImage$Image$img_Player*TEXTURE*IMAGE SET " 
						+ mascot_infobar_left_path + team.getTeamBadge() + "\0");
				break;
			}

			TimeUnit.MILLISECONDS.sleep(4);
			switch (captainWicketKeeper.toUpperCase()) {
			case "CAPTAIN":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$Role_Grp$WithImage$txt_Role*GEOM*TEXT SET " + captainWicketKeeper.toUpperCase() + " - " + Home_or_Away + "\0");
				break;
			case "PLAYER OF THE MATCH":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$Role_Grp$WithImage$txt_Role*GEOM*TEXT SET " + captainWicketKeeper.toUpperCase() + "\0");
				break;
			case "GAME CHANGER":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$Role_Grp$WithImage$txt_Role*GEOM*TEXT SET " + "GAME CHANGER OF THE MATCH" + "\0");
				break;
			case "PLAYER":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_NameSuper$All_Graphics$Main$AllGraphics$Side" + whichSide + "$Data_Grp$Role_Grp$WithImage$txt_Role*GEOM*TEXT SET " + Home_or_Away + "\0");
				break;
			}
			TimeUnit.MILLISECONDS.sleep(100);
		}
	}
	
	public void populatePlayerTackle(PrintWriter print_writer, String viz_scene,int playerId, String playerOfMatchOrNot,String Photo, List<Player> plyr, Match match, String broadcaster, 
			KabaddiService kabaddiservice, Configurations config, int which_side) throws InterruptedException {
		if (match == null) {
			this.status = "ERROR: Match is null";
		} else {
			
			Player player = kabaddiservice.getAllPlayer().stream().filter(plyrs -> plyrs.getPlayerId() == playerId).findAny().orElse(null);
			Team team = kabaddiservice.getTeams().stream().filter(tms -> tms.getTeamId() == player.getTeamId()).findAny().orElse(null);
			
			if(scorebug.isScorebug_on_screen()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$ShiftX_ForInfobar*TRANSFORMATION*POSITION*X SET 129.0\0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$ShiftX_ForInfobar*TRANSFORMATION*POSITION*X SET 0.0\0");
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$select_Graphics*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$select_StatNumber*FUNCTION*Omo*vis_con SET 3\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$MainBaseGrp$Side" + which_side + "$img_base1*TEXTURE*IMAGE SET " + base_path1 + team.getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Name_Grp$img_Text1*TEXTURE*IMAGE SET " + text_path1 
					+ team.getTeamBadge() + "\0");
			
			for(int i=1;i<=3;i++) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$" + i + 
						"$select_Highlight*FUNCTION*Omo*vis_con SET 0\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$" + i + 
						"$Dehighlight$Text$select_LineNumber*FUNCTION*Omo*vis_con SET 1\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$" + i + 
						"$Dehighlight$Base$img_Base2*TEXTURE*IMAGE SET " + base_path2 + team.getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$" + i + 
						"$Dehighlight$Text$img_Text2*TEXTURE*IMAGE SET " + text_path2 + team.getTeamBadge() + "\0");
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Header$Side" + which_side + "$select_SubHeaderStyle*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$PlayerImage$select_Image*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Name_Grp$select_NamePosition*FUNCTION*Omo*vis_con SET 1\0");
			
			if(playerOfMatchOrNot.equalsIgnoreCase("DEFENDER_OF_THE_MATCH")) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$$gfx_LowerThird$All_Graphics$Header$Side" + which_side + "$WithImage$txt_Head*GEOM*TEXT SET " + "DEFENDER OF THE MATCH" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$$gfx_LowerThird$All_Graphics$Header$Side" + which_side + "$WithImage$txt_SubHead*GEOM*TEXT SET \0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$$gfx_LowerThird$All_Graphics$Header$Side" + which_side + "$WithImage$txt_Head*GEOM*TEXT SET " + "TONIGHT" + "\0");
//				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$$gfx_LowerThird$All_Graphics$Header$Side" + which_side + "$WithImage$txt_SubHead*GEOM*TEXT SET " + 
//						(player.getRole() != null ? player.getRole().toUpperCase() : "") + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$$gfx_LowerThird$All_Graphics$Header$Side" + which_side + "$WithImage$txt_SubHead*GEOM*TEXT SET \0");
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Name_Grp$WithImage$txt_Name"
					+ "*GEOM*TEXT SET " + player.getFull_name() + "\0");
			
			switch (Photo.toUpperCase()) {
			case "WITH_PHOTO":
				if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$PlayerImage$Image$img_Player*TEXTURE*IMAGE SET " + 
							photo_path + team.getTeamBadge() + SMALL_512 + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				} else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$PlayerImage$Image$img_Player*TEXTURE*IMAGE SET " + 
							"\\\\" + config.getIpAddress() + "\\\\" + local_photo_path+ team.getTeamBadge().toUpperCase() + SMALL_512 + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				}
				break;
			case "WITHOUT_PHOTO":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$PlayerImage$Image$img_Player*TEXTURE*IMAGE SET " + 
						mascot_infobar_left_path + team.getTeamBadge() + " \0");
				break;
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$1$Dehighlight"
					+ "$Text$2Line$txt_Title*GEOM*TEXT SET " + "TACKLES" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$2$Dehighlight"
					+ "$Text$2Line$txt_Title*GEOM*TEXT SET " + "TACKLE PTS" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$3$Dehighlight"
					+ "$Text$2Line$txt_Title*GEOM*TEXT SET " + "TACKLE SR" + "\0");
			
			if(Integer.parseInt(team.getTeamApiId()) == Integer.parseInt(match.getApi_Match().getHomeTeam().getTeamApiId())) {
				for(PlayerStats plyrStat : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
					if(Integer.valueOf(plyrStat.getPlayerId()) == Integer.parseInt(player.getPlayerAPIId())) {
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$1$Dehighlight$Text$2Line$"
								+ "txt_StatValue*GEOM*TEXT SET " + plyrStat.getTackles().get(0).getTotalTackles() + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$2$Dehighlight$Text$2Line$"
								+ "txt_StatValue*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$3$Dehighlight$Text$2Line$"
								+ "txt_StatValue*GEOM*TEXT SET -\0");

						if(plyrStat.getTackles().get(0).getTotalTackles() > 0) {
							double sr_val = ((plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() / 
									(double)plyrStat.getTackles().get(0).getTotalTackles()));
							sr_val = sr_val* 100;
							
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$3$Dehighlight$Text$2Line$"
									+ "txt_StatValue*GEOM*TEXT SET " + (sr_val > 0 ? (int)sr_val : "-") + "\0");
						}
					}
				}
			}else if(Integer.parseInt(team.getTeamApiId()) == Integer.valueOf(match.getApi_Match().getAwayTeam().getTeamApiId())) {
				for(PlayerStats plyrStat : match.getApi_Match().getAwayTeamStats().getPlayerStats()) {
					if(Integer.valueOf(plyrStat.getPlayerId()) == Integer.parseInt(player.getPlayerAPIId())) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$1$Dehighlight$Text$2Line$"
								+ "txt_StatValue*GEOM*TEXT SET " + plyrStat.getTackles().get(0).getTotalTackles() + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$2$Dehighlight$Text$2Line$"
								+ "txt_StatValue*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$3$Dehighlight$Text$2Line$"
								+ "txt_StatValue*GEOM*TEXT SET -\0");
						
						if(plyrStat.getTackles().get(0).getTotalTackles() > 0) {
							double sr_val = (((double)plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() / 
									(double)plyrStat.getTackles().get(0).getTotalTackles()) * 100);
							
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$3$Dehighlight$Text$2Line$"
									+ "txt_StatValue*GEOM*TEXT SET " + (sr_val > 0 ? (int)sr_val : "-") + "\0");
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
			
			if(scorebug.isScorebug_on_screen()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SuperPoints$All_Graphics$ShiftX_ForInfobar*TRANSFORMATION*POSITION*X SET 129.0\0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SuperPoints$All_Graphics$ShiftX_ForInfobar*TRANSFORMATION*POSITION*X SET 0.0\0");
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SuperPoints$All_Graphics$Main$MainBaseGrp$img_base1*TEXTURE*IMAGE SET " + base_path1 + team.getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SuperPoints$All_Graphics$Main$AllGraphics$Image$Name_Grp$img_Text1*TEXTURE*IMAGE SET " + text_path1 + team.getTeamBadge() + "\0");
			
			for(int i=1;i<=2;i++) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$PlayerStat$Data_Grp$Stats_Grp$2_Stats$" + i + "$select_Highlight*FUNCTION*Omo*vis_con SET 0\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$PlayerStat$Data_Grp$Stats_Grp$2_Stats$" + i + "$Dehighlight$Text$select_LineNumber*FUNCTION*Omo*vis_con SET 1\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$PlayerStat$Data_Grp$Stats_Grp$2_Stats$" + i + "$Dehighlight$Base$img_Base2*TEXTURE*IMAGE SET " 
						+ base_path2 + team.getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$PlayerStat$Data_Grp$Stats_Grp$2_Stats$" + i + "$Dehighlight$Text$img_Text2*TEXTURE*IMAGE SET " 
						+ text_path2 + team.getTeamBadge() + "\0");
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SuperPoints$All_Graphics$Main$AllGraphics$Image$Name_Grp$txt_Name*GEOM*TEXT SET " + player.getFull_name() + "\0");
			
			switch (Photo.toUpperCase()) {
			case "WITH_PHOTO":
				if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SuperPoints$All_Graphics$Main$AllGraphics$Image$PlayerImage$Image$img_Player*TEXTURE*IMAGE SET " + 
							photo_path + team.getTeamBadge() + SMALL_512 + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				} else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SuperPoints$All_Graphics$Main$AllGraphics$Image$PlayerImage$Image$img_Player*TEXTURE*IMAGE SET " + 
							"\\\\" + config.getIpAddress() + local_photo_path + team.getTeamBadge().toUpperCase() + SMALL_512 + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				}
				break;
			case "WITHOUT_PHOTO":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SuperPoints$All_Graphics$Main$AllGraphics$Image$PlayerImage$Image$img_Player*TEXTURE*IMAGE SET " + 
						mascot_infobar_left_path + team.getTeamBadge() + " \0");
				break;
			}
			
			switch (superTenOrHighFive.toUpperCase()) {
			case "SUPERTEN":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SuperPoints$All_Graphics$Header$WithImage$txt_SubHead*GEOM*TEXT SET " + "SUPER 10" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SuperPoints$All_Graphics$Main$AllGraphics$Animatuon$txt_Event*GEOM*TEXT SET " + "SUPER 10" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SuperPoints$All_Graphics$Main$AllGraphics$Animatuon$img_Text1*GEOM*TEXT SET " + "SUPER 10" + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SuperPoints$All_Graphics$Main$AllGraphics$PlayerStat$Data_Grp$Stats_Grp$2_Stats$1$Dehighlight$2Line"
						+ "$txt_Title*GEOM*TEXT SET " + "RAIDS" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SuperPoints$All_Graphics$Main$AllGraphics$PlayerStat$Data_Grp$Stats_Grp$2_Stats$2$Dehighlight$2Line"
						+ "$txt_Title*GEOM*TEXT SET " + "RAID POINTS" + "\0");
				
				if(Integer.parseInt(team.getTeamApiId()) == Integer.parseInt(match.getHomeTeam().getTeamApiId())) {
					for(PlayerStats plyrstats : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
						if(plyrstats.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SuperPoints$All_Graphics$Main$AllGraphics$PlayerStat$Data_Grp$Stats_Grp$2_Stats$1$Dehighlight$2Line"
									+ "$txt_StatValue*GEOM*TEXT SET " + plyrstats.getRaids().get(0).getTotalRaids() + "\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SuperPoints$All_Graphics$Main$AllGraphics$PlayerStat$Data_Grp$Stats_Grp$2_Stats$2$Dehighlight$2Line"
									+ "$txt_StatValue*GEOM*TEXT SET " + plyrstats.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
						}
					}
				}else if(Integer.parseInt(team.getTeamApiId()) == Integer.parseInt(match.getAwayTeam().getTeamApiId())) {
					for(PlayerStats plyrstats : match.getApi_Match().getAwayTeamStats().getPlayerStats()) {
						if(plyrstats.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SuperPoints$All_Graphics$Main$AllGraphics$PlayerStat$Data_Grp$Stats_Grp$2_Stats$1$Dehighlight$2Line"
									+ "$txt_StatValue*GEOM*TEXT SET " + plyrstats.getRaids().get(0).getTotalRaids() + "\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SuperPoints$All_Graphics$Main$AllGraphics$PlayerStat$Data_Grp$Stats_Grp$2_Stats$2$Dehighlight$2Line"
									+ "$txt_StatValue*GEOM*TEXT SET " + plyrstats.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
						}
					}
				}
				break;

			case "HIGHFIVE":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SuperPoints$All_Graphics$Header$WithImage$txt_SubHead*GEOM*TEXT SET " + "HIGH-5" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SuperPoints$All_Graphics$Main$AllGraphics$Animatuon$txt_Event*GEOM*TEXT SET " + "HIGH-5" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SuperPoints$All_Graphics$Main$AllGraphics$Animatuon$img_Text1*GEOM*TEXT SET " + "HIGH-5" + "\0");
				
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SuperPoints$All_Graphics$Main$AllGraphics$PlayerStat$Data_Grp$Stats_Grp$2_Stats$1$Dehighlight$2Line"
						+ "$txt_Title*GEOM*TEXT SET " + "TACKLES" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SuperPoints$All_Graphics$Main$AllGraphics$PlayerStat$Data_Grp$Stats_Grp$2_Stats$2$Dehighlight$2Line"
						+ "$txt_Title*GEOM*TEXT SET " + "TACKLE POINTS" + "\0");
				
				if(Integer.parseInt(team.getTeamApiId()) == Integer.parseInt(match.getHomeTeam().getTeamApiId())) {
					for(PlayerStats plyrstats : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
						if(plyrstats.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SuperPoints$All_Graphics$Main$AllGraphics$PlayerStat$Data_Grp$Stats_Grp$2_Stats$1$Dehighlight$2Line"
									+ "$txt_StatValue*GEOM*TEXT SET " + plyrstats.getTackles().get(0).getTotalTackles() + "\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SuperPoints$All_Graphics$Main$AllGraphics$PlayerStat$Data_Grp$Stats_Grp$2_Stats$2$Dehighlight$2Line"
									+ "$txt_StatValue*GEOM*TEXT SET " + plyrstats.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
						}
					}
				}else if(Integer.parseInt(team.getTeamApiId()) == Integer.parseInt(match.getAwayTeam().getTeamApiId())) {
					for(PlayerStats plyrstats : match.getApi_Match().getAwayTeamStats().getPlayerStats()) {
						if(plyrstats.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SuperPoints$All_Graphics$Main$AllGraphics$PlayerStat$Data_Grp$Stats_Grp$2_Stats$1$Dehighlight$2Line"
									+ "$txt_StatValue*GEOM*TEXT SET " + plyrstats.getTackles().get(0).getTotalTackles() + "\0");
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_SuperPoints$All_Graphics$Main$AllGraphics$PlayerStat$Data_Grp$Stats_Grp$2_Stats$2$Dehighlight$2Line"
									+ "$txt_StatValue*GEOM*TEXT SET " + plyrstats.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
						}
					}
				}
				break;
			}
		}
	}
	
	public void populateThisSeriesStats(PrintWriter print_writer,List<PlayerPreMatchData> playerPreMatchData,String viz_scene,int playerId, String raiderOrDefender,String withOrWithoutPhoto, 
			String showData,Match match, String broadcaster, KabaddiService kabaddiservice, Configurations config, String whatToProcess, int which_side) {
		if (match == null) {
			this.status = "ERROR: Match is null";
		} else {
			double sr_val = 0;
			int number_stats = 0;
			
			List<PlayerPreMatchData> pastAndCurrData = new ArrayList<PlayerPreMatchData>();
			//List<PlayerPreMatchData> playerPreMatchDataList =  KabaddiFunctions.getPlayerPreMatchData(match, kabaddiService);
			if(showData.equalsIgnoreCase("WITHOUT_CUR")) {
				pastAndCurrData = playerPreMatchData;
				
			}else if(showData.equalsIgnoreCase("WITH_CUR")) {
				pastAndCurrData = KabaddiFunctions.getPastAndCurrentMatchData(playerPreMatchData, match, kabaddiservice);
				
			}
			
//			List<PlayerPreMatchData> pastAndCurrData = KabaddiFunctions.getPastAndCurrentMatchData(playerPreMatchData, match, kabaddiservice);
			
			Player player = kabaddiservice.getAllPlayer().stream().filter(plyr->plyr.getPlayerId() == playerId).findAny().orElse(null);
			Team team = kabaddiservice.getTeams().stream().filter(tm->tm.getTeamId() == player.getTeamId()).findAny().orElse(null);
			
			PlayerPreMatchData pmData = pastAndCurrData.stream().filter(pdata->pdata.getPlayerId() == Integer.valueOf(player.getPlayerAPIId())).findAny().orElse(null);
			System.out.println(pmData.toString());
			
			if(scorebug.isScorebug_on_screen()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$ShiftX_ForInfobar*TRANSFORMATION*POSITION*X SET 129.0\0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$ShiftX_ForInfobar*TRANSFORMATION*POSITION*X SET 0.0\0");
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$select_Graphics*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$MainBaseGrp$Side" + which_side + "$img_base1*TEXTURE*IMAGE SET " + base_path1 + team.getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Name_Grp$img_Text1*TEXTURE*IMAGE SET " + text_path1 
					+ team.getTeamBadge() + "\0");
			
			switch(whatToProcess.toUpperCase()) {
			case "POPULATE-L3-THIS_SERIES_HOME":
				number_stats = 4;
				break;
			case "POPULATE-L3-THIS_SERIES_SUPER_RAIDS_TACKLES":
				number_stats = 3;
				break;
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$select_StatNumber"
					+ "*FUNCTION*Omo*vis_con SET " + number_stats + "\0");
			for(int i=1;i<=number_stats;i++) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$" + number_stats + "_Stats$" + i + 
						"$select_Highlight*FUNCTION*Omo*vis_con SET 0\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$" + number_stats + "_Stats$" + i + 
						"$Dehighlight$Text$select_LineNumber*FUNCTION*Omo*vis_con SET 1\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$" + number_stats + "_Stats$" + i + 
						"$Dehighlight$Base$img_Base2*TEXTURE*IMAGE SET " + base_path2 + team.getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$" + number_stats + "_Stats$" + i + 
						"$Dehighlight$Text$img_Text2*TEXTURE*IMAGE SET " + text_path2 + team.getTeamBadge() + "\0");
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Header$Side" + which_side + "$select_SubHeaderStyle*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$PlayerImage$select_Image*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Name_Grp$select_NamePosition*FUNCTION*Omo*vis_con SET 1\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Name_Grp$WithImage$txt_Name"
					+ "*GEOM*TEXT SET " + player.getFull_name() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$$gfx_LowerThird$All_Graphics$Header$Side" + which_side + "$WithImage$txt_Head*GEOM*TEXT SET " + match.getTournament() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$$gfx_LowerThird$All_Graphics$Header$Side" + which_side + "$WithImage$txt_SubHead*GEOM*TEXT SET \0");
			
			switch (withOrWithoutPhoto.toUpperCase()) {
			case "WITH_PHOTO":
				if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$PlayerImage$Image$img_Player*TEXTURE*IMAGE SET " + 
							photo_path + team.getTeamBadge() + SMALL_512 + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				} else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$PlayerImage$Image$img_Player*TEXTURE*IMAGE SET " + 
							"\\\\" + config.getIpAddress() + "\\\\" + local_photo_path + team.getTeamBadge().toUpperCase() + SMALL_512 + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				}
				break;
			case "WITHOUT_PHOTO":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$PlayerImage$Image$img_Player*TEXTURE*IMAGE SET " + 
						mascot_infobar_left_path + team.getTeamBadge() + " \0");
				break;
			}
			
			switch(raiderOrDefender.toUpperCase()) {
			case "RAIDER":
				switch(whatToProcess.toUpperCase()) {
				case "POPULATE-L3-THIS_SERIES_HOME":
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$1$Dehighlight"
							+ "$Text$2Line$txt_Title*GEOM*TEXT SET " + "MATCHES" + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$2$Dehighlight"
							+ "$Text$2Line$txt_Title*GEOM*TEXT SET " + "RAID PTS" + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$3$Dehighlight"
							+ "$Text$2Line$txt_Title*GEOM*TEXT SET " + "RAID SR" + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$4$Dehighlight"
							+ "$Text$2Line$txt_Title*GEOM*TEXT SET " + "SUPER 10s" + "\0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$1$Dehighlight$Text$2Line$"
							+ "txt_StatValue*GEOM*TEXT SET " + pmData.getMatches() + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$2$Dehighlight$Text$2Line$"
							+ "txt_StatValue*GEOM*TEXT SET " + pmData.getTotalRaidPoints() + "\0");
					
					if(pmData.getTotalRaids()>0) {
						sr_val = ((double)  pmData.getTotalRaidPoints()/(double) pmData.getTotalRaids())* 100;
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$3$Dehighlight$Text$2Line$"
								+ "txt_StatValue*GEOM*TEXT SET " + (int)sr_val + "\0");
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$3$Dehighlight$Text$2Line$"
								+ "txt_StatValue*GEOM*TEXT SET -\0");
					}
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$4$Dehighlight$Text$2Line$"
							+ "txt_StatValue*GEOM*TEXT SET " + (pmData.getSuperTen()>0 ? pmData.getSuperTen() : "-") + "\0");
					break;
				case "POPULATE-L3-THIS_SERIES_SUPER_RAIDS_TACKLES":
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$1$Dehighlight"
							+ "$Text$2Line$txt_Title*GEOM*TEXT SET " + "RAID PTS" + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$2$Dehighlight"
							+ "$Text$2Line$txt_Title*GEOM*TEXT SET " + "RAID SR" + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$3$Dehighlight"
							+ "$Text$2Line$txt_Title*GEOM*TEXT SET " + "SUPER RAIDS" + "\0");
					
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$1$Dehighlight$Text$2Line$"
							+ "txt_StatValue*GEOM*TEXT SET " + pmData.getTotalRaidPoints() + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$3$Dehighlight$Text$2Line$"
							+ "txt_StatValue*GEOM*TEXT SET " + (pmData.getSuperRaids()>0 ? pmData.getSuperRaids() : "-") + "\0");
					
					if(pmData.getTotalRaids()>0) {
						sr_val = ((double)  pmData.getTotalRaidPoints()/(double) pmData.getTotalRaids())* 100;
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$2$Dehighlight$Text$2Line$"
								+ "txt_StatValue*GEOM*TEXT SET " + (int)sr_val + "\0");
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$2$Dehighlight$Text$2Line$"
								+ "txt_StatValue*GEOM*TEXT SET -\0");
					}
					break;
				}
				break;
				
			case "DEFENDER":
				switch(whatToProcess.toUpperCase()) {
				case "POPULATE-L3-THIS_SERIES_HOME":
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$1$Dehighlight"
							+ "$Text$2Line$txt_Title*GEOM*TEXT SET " + "MATCHES" + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$2$Dehighlight"
							+ "$Text$2Line$txt_Title*GEOM*TEXT SET " + "TACKLE PTS" + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$3$Dehighlight"
							+ "$Text$2Line$txt_Title*GEOM*TEXT SET " + "TACKLE SR" + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$4$Dehighlight"
							+ "$Text$2Line$txt_Title*GEOM*TEXT SET " + "HIGH-5s" + "\0");
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$1$Dehighlight$Text$2Line$"
							+ "txt_StatValue*GEOM*TEXT SET " + pmData.getMatches() + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$2$Dehighlight$Text$2Line$"
							+ "txt_StatValue*GEOM*TEXT SET " + pmData.getTotalTacklePoints() + "\0");
					
					if(pmData.getTotalTackles()>0) {
						sr_val = ((double)  pmData.getTotalTacklePoints()/(double) pmData.getTotalTackles())* 100;
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$3$Dehighlight$Text$2Line$"
								+ "txt_StatValue*GEOM*TEXT SET " + (int)sr_val + "\0");
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$3$Dehighlight$Text$2Line$"
								+ "txt_StatValue*GEOM*TEXT SET -\0");
					}
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$4$Dehighlight$Text$2Line$"
							+ "txt_StatValue*GEOM*TEXT SET " + (pmData.getHighFive()>0 ? pmData.getHighFive() : "-") + "\0");
					break;
				case "POPULATE-L3-THIS_SERIES_SUPER_RAIDS_TACKLES":
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$1$Dehighlight"
							+ "$Text$2Line$txt_Title*GEOM*TEXT SET " + "TACKLE PTS" + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$2$Dehighlight"
							+ "$Text$2Line$txt_Title*GEOM*TEXT SET " + "TACKLE SR" + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$3$Dehighlight"
							+ "$Text$2Line$txt_Title*GEOM*TEXT SET " + "SUPER TACKLE" + "\0");
					
					
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$1$Dehighlight$Text$2Line$"
							+ "txt_StatValue*GEOM*TEXT SET " + pmData.getTotalTacklePoints() + "\0");
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$3$Dehighlight$Text$2Line$"
							+ "txt_StatValue*GEOM*TEXT SET " + (pmData.getSuperTackle()>0 ? pmData.getSuperTackle() : "-") + "\0");
					
					if(pmData.getTotalTackles()>0) {
						sr_val = ((double)  pmData.getTotalTacklePoints()/(double) pmData.getTotalTackles())* 100;
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$2$Dehighlight$Text$2Line$"
								+ "txt_StatValue*GEOM*TEXT SET " + (int)sr_val + "\0");
					}else {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$2$Dehighlight$Text$2Line$"
								+ "txt_StatValue*GEOM*TEXT SET -\0");
					}
					break;
				}
				break;
			}
		}
	}
	
	public void populatePlayerRaid(PrintWriter print_writer, String viz_scene, int playerId, String playerOfMatchOrNot, String Photo,List<Player> plyr, Match match, 
			String broadcaster, KabaddiService kabaddiservice, Configurations config, int which_side) throws InterruptedException {
		if (match == null) {
			this.status = "ERROR: Match is null";
		} else {
			
			Player player = kabaddiservice.getAllPlayer().stream().filter(plyrs -> plyrs.getPlayerId() == playerId).findAny().orElse(null);
			Team team = kabaddiservice.getTeams().stream().filter(tms -> tms.getTeamId() == player.getTeamId()).findAny().orElse(null);
			
			if(scorebug.isScorebug_on_screen()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$ShiftX_ForInfobar*TRANSFORMATION*POSITION*X SET 129.0\0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$ShiftX_ForInfobar*TRANSFORMATION*POSITION*X SET 0.0\0");
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$select_Graphics*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$select_StatNumber*FUNCTION*Omo*vis_con SET 3\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$MainBaseGrp$Side" + which_side + "$img_base1*TEXTURE*IMAGE SET " + base_path1 + team.getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Name_Grp$img_Text1*TEXTURE*IMAGE SET " + text_path1 
					+ team.getTeamBadge() + "\0");
			
			for(int i=1;i<=3;i++) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$" + i + 
						"$select_Highlight*FUNCTION*Omo*vis_con SET 0\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$" + i + 
						"$Dehighlight$Text$select_LineNumber*FUNCTION*Omo*vis_con SET 1\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$" + i + 
						"$Dehighlight$Base$img_Base2*TEXTURE*IMAGE SET " + base_path2 + team.getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$" + i + 
						"$Dehighlight$Text$img_Text2*TEXTURE*IMAGE SET " + text_path2 + team.getTeamBadge() + "\0");
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Header$Side" + which_side + "$select_SubHeaderStyle*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$PlayerImage$select_Image*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Name_Grp$select_NamePosition*FUNCTION*Omo*vis_con SET 1\0");
			
			if(playerOfMatchOrNot.equalsIgnoreCase("RAIDER_OF_THE_MATCH")) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$$gfx_LowerThird$All_Graphics$Header$Side" + which_side + "$WithImage$txt_Head*GEOM*TEXT SET " + "RAIDER OF THE MATCH" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$$gfx_LowerThird$All_Graphics$Header$Side" + which_side + "$WithImage$txt_SubHead*GEOM*TEXT SET \0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$$gfx_LowerThird$All_Graphics$Header$Side" + which_side + "$WithImage$txt_Head*GEOM*TEXT SET " + "TONIGHT" + "\0");
//				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$$gfx_LowerThird$All_Graphics$Header$Side" + which_side + "$WithImage$txt_SubHead*GEOM*TEXT SET " + 
//						(player.getRole() != null ? player.getRole().toUpperCase() : "") + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$$gfx_LowerThird$All_Graphics$Header$Side" + which_side + "$WithImage$txt_SubHead*GEOM*TEXT SET \0");
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Name_Grp$WithImage$txt_Name"
					+ "*GEOM*TEXT SET " + player.getFull_name() + "\0");
			
			switch (Photo.toUpperCase()) {
			case "WITH_PHOTO":
				if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$PlayerImage$Image$img_Player*TEXTURE*IMAGE SET " + 
							photo_path + team.getTeamBadge() + SMALL_512 + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				} else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$PlayerImage$Image$img_Player*TEXTURE*IMAGE SET " + 
							"\\\\" + config.getIpAddress() + "\\\\" + local_photo_path+ team.getTeamBadge().toUpperCase() + SMALL_512 + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				}
				break;
			case "WITHOUT_PHOTO":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$PlayerImage$Image$img_Player*TEXTURE*IMAGE SET " + 
						mascot_infobar_left_path + team.getTeamBadge() + " \0");
				break;
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$1$Dehighlight"
					+ "$Text$2Line$txt_Title*GEOM*TEXT SET " + "RAIDS" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$2$Dehighlight"
					+ "$Text$2Line$txt_Title*GEOM*TEXT SET " + "RAID PTS" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$3$Dehighlight"
					+ "$Text$2Line$txt_Title*GEOM*TEXT SET " + "RAID SR" + "\0");
			
			if(Integer.parseInt(team.getTeamApiId()) == Integer.parseInt(match.getApi_Match().getHomeTeam().getTeamApiId())) {
				for(PlayerStats plyrStat : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
					if(Integer.valueOf(plyrStat.getPlayerId()) == Integer.parseInt(player.getPlayerAPIId())) {
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$1$Dehighlight$Text$2Line$"
								+ "txt_StatValue*GEOM*TEXT SET " + plyrStat.getRaids().get(0).getTotalRaids() + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$2$Dehighlight$Text$2Line$"
								+ "txt_StatValue*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$3$Dehighlight$Text$2Line$"
								+ "txt_StatValue*GEOM*TEXT SET -\0");
						
						if(plyrStat.getRaids().get(0).getTotalRaids() > 0) {
							double sr_val = (((double)plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() / 
									(double)plyrStat.getRaids().get(0).getTotalRaids()) * 100);
							
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$3$Dehighlight$Text$2Line$"
									+ "txt_StatValue*GEOM*TEXT SET " + (sr_val > 0 ? (int)sr_val : "-") + "\0");
						}
					}
				}
			}else if(Integer.parseInt(team.getTeamApiId()) == Integer.valueOf(match.getApi_Match().getAwayTeam().getTeamApiId())) {
				for(PlayerStats plyrStat : match.getApi_Match().getAwayTeamStats().getPlayerStats()) {
					if(Integer.valueOf(plyrStat.getPlayerId()) == Integer.parseInt(player.getPlayerAPIId())) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$1$Dehighlight$Text$2Line$"
								+ "txt_StatValue*GEOM*TEXT SET " + plyrStat.getRaids().get(0).getTotalRaids() + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$2$Dehighlight$Text$2Line$"
								+ "txt_StatValue*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$3$Dehighlight$Text$2Line$"
								+ "txt_StatValue*GEOM*TEXT SET -\0");
						
						if(plyrStat.getRaids().get(0).getTotalRaids() > 0) {
							double sr_val = (((double)plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() / 
									(double)plyrStat.getRaids().get(0).getTotalRaids()) * 100);
							
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$3_Stats$3$Dehighlight$Text$2Line$"
									+ "txt_StatValue*GEOM*TEXT SET " + (sr_val > 0 ? (int)sr_val : "-") + "\0");
						}
					}
				}
			}
		}
	}
	
	public void populatePlayerAllRound(PrintWriter print_writer, String viz_scene,int playerId, String playerOfMatchOrNot,String Photo, List<Player> plyr, Match match, 
			String broadcaster, KabaddiService kabaddiservice, Configurations config, int which_side) throws InterruptedException {
		if (match == null) {
			this.status = "ERROR: Match is null";
		} else {
			
			Player player = kabaddiservice.getAllPlayer().stream().filter(plyrs -> plyrs.getPlayerId() == playerId).findAny().orElse(null);
			Team team = kabaddiservice.getTeams().stream().filter(tms -> tms.getTeamId() == player.getTeamId()).findAny().orElse(null);
			
			if(scorebug.isScorebug_on_screen()) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$ShiftX_ForInfobar*TRANSFORMATION*POSITION*X SET 129.0\0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$ShiftX_ForInfobar*TRANSFORMATION*POSITION*X SET 0.0\0");
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$select_Graphics*FUNCTION*Omo*vis_con SET 0\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$select_StatNumber*FUNCTION*Omo*vis_con SET 4\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$MainBaseGrp$Side" + which_side + "$img_base1*TEXTURE*IMAGE SET " + base_path1 + team.getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Name_Grp$img_Text1*TEXTURE*IMAGE SET " + text_path1 
					+ team.getTeamBadge() + "\0");
			
			for(int i=1;i<=4;i++) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$" + i + 
						"$select_Highlight*FUNCTION*Omo*vis_con SET 0\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$" + i + 
						"$Dehighlight$Text$select_LineNumber*FUNCTION*Omo*vis_con SET 1\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$" + i + 
						"$Dehighlight$Base$img_Base2*TEXTURE*IMAGE SET " + base_path2 + team.getTeamBadge() + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$" + i + 
						"$Dehighlight$Text$img_Text2*TEXTURE*IMAGE SET " + text_path2 + team.getTeamBadge() + "\0");
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Header$Side" + which_side + "$select_SubHeaderStyle*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$PlayerImage$select_Image*FUNCTION*Omo*vis_con SET 1\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Name_Grp$select_NamePosition*FUNCTION*Omo*vis_con SET 1\0");
			
			if(playerOfMatchOrNot.equalsIgnoreCase("ALLROUNDER_OF_THE_MATCH")) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$$gfx_LowerThird$All_Graphics$Header$Side" + which_side + "$WithImage$txt_Head*GEOM*TEXT SET " + "ALL-ROUNDER OF THE MATCH" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$$gfx_LowerThird$All_Graphics$Header$Side" + which_side + "$WithImage$txt_SubHead*GEOM*TEXT SET \0");
			}else {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$$gfx_LowerThird$All_Graphics$Header$Side" + which_side + "$WithImage$txt_Head*GEOM*TEXT SET " + "TONIGHT" + "\0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$$gfx_LowerThird$All_Graphics$Header$Side" + which_side + "$WithImage$txt_SubHead*GEOM*TEXT SET " + 
						(player.getRole() != null ? player.getRole().toUpperCase() : "") + "\0");
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Name_Grp$WithImage$txt_Name"
					+ "*GEOM*TEXT SET " + player.getFull_name() + "\0");
			
			switch (Photo.toUpperCase()) {
			case "WITH_PHOTO":
				if (config.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$PlayerImage$Image$img_Player*TEXTURE*IMAGE SET " + 
							photo_path + team.getTeamBadge() + SMALL_512 + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				} else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$PlayerImage$Image$img_Player*TEXTURE*IMAGE SET " + 
							"\\\\" + config.getIpAddress() + "\\\\" + local_photo_path + team.getTeamBadge().toUpperCase() + SMALL_512 + player.getPhoto() + KabaddiUtil.PNG_EXTENSION + " \0");
				}
				break;
			case "WITHOUT_PHOTO":
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$PlayerImage$Image$img_Player*TEXTURE*IMAGE SET " + 
						mascot_infobar_left_path + team.getTeamBadge() + " \0");
				break;
			}
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$1$Dehighlight"
					+ "$Text$2Line$txt_Title*GEOM*TEXT SET " + "RAIDS" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$2$Dehighlight"
					+ "$Text$2Line$txt_Title*GEOM*TEXT SET " + "RAID PTS" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$3$Dehighlight"
					+ "$Text$2Line$txt_Title*GEOM*TEXT SET " + "TACKLES" + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$4$Dehighlight"
					+ "$Text$2Line$txt_Title*GEOM*TEXT SET " + "TACKLE PTS" + "\0");
			
			if(Integer.parseInt(team.getTeamApiId()) == Integer.parseInt(match.getApi_Match().getHomeTeam().getTeamApiId())) {
				for(PlayerStats plyrStat : match.getApi_Match().getHomeTeamStats().getPlayerStats()) {
					if(Integer.valueOf(plyrStat.getPlayerId()) == Integer.parseInt(player.getPlayerAPIId())) {
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$1$Dehighlight$Text$2Line$"
								+ "txt_StatValue*GEOM*TEXT SET " + plyrStat.getRaids().get(0).getTotalRaids() + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$2$Dehighlight$Text$2Line$"
								+ "txt_StatValue*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$3$Dehighlight$Text$2Line$"
								+ "txt_StatValue*GEOM*TEXT SET " + plyrStat.getTackles().get(0).getTotalTackles() + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$4$Dehighlight$Text$2Line$"
								+ "txt_StatValue*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
					}
				}
			}else if(Integer.parseInt(team.getTeamApiId()) == Integer.valueOf(match.getApi_Match().getAwayTeam().getTeamApiId())) {
				for(PlayerStats plyrStat : match.getApi_Match().getAwayTeamStats().getPlayerStats()) {
					if(Integer.valueOf(plyrStat.getPlayerId()) == Integer.parseInt(player.getPlayerAPIId())) {
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$1$Dehighlight$Text$2Line$"
								+ "txt_StatValue*GEOM*TEXT SET " + plyrStat.getRaids().get(0).getTotalRaids() + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$2$Dehighlight$Text$2Line$"
								+ "txt_StatValue*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getRaid_points().get(0).getTotalRaidPoints() + "\0");
						
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$3$Dehighlight$Text$2Line$"
								+ "txt_StatValue*GEOM*TEXT SET " + plyrStat.getTackles().get(0).getTotalTackles() + "\0");
						print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_LowerThird$All_Graphics$Main$AllGraphics$Side" + which_side + "$PlayerStat$Data_Grp$Stats_Grp$4_Stats$4$Dehighlight$Text$2Line$"
								+ "txt_StatValue*GEOM*TEXT SET " + plyrStat.getPoints().get(0).getTackle_points().get(0).getTotalTacklePoints() + "\0");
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
			String time = "";
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$MatchNumber$txt_MatchNumber*GEOM*TEXT SET " + 
					match.getHomeTeamScore() + " - " + match.getAwayTeamScore() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$Team1$DataGrp$Main_Base_Grp$img_Base1*TEXTURE*IMAGE SET " + base_path1 + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$Team1$DataGrp$Name$img_Text1*TEXTURE*IMAGE SET " + text_path1 + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$Team1$Mascot$Img_Mascot*TEXTURE*IMAGE SET " + mascot_left_path + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$Team1$DataGrp$Name$txt_TeamName*GEOM*TEXT SET " + match.getHomeTeam().getTeamName1() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$Team2$DataGrp$Main_Base_Grp$img_Base1*TEXTURE*IMAGE SET " + base_path1 + match.getAwayTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$Team2$DataGrp$Name$img_Text1*TEXTURE*IMAGE SET " + text_path1 + match.getAwayTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$Team2$Mascot$Img_Mascot*TEXTURE*IMAGE SET " + mascot_right_path + match.getAwayTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$Team2$DataGrp$Name$txt_TeamName*GEOM*TEXT SET " + match.getAwayTeam().getTeamName1() + "\0");
			
			switch (match.getClock().getMatchHalves().toUpperCase()) {
			case KabaddiUtil.EXTRA1: case KabaddiUtil.EXTRA2:
				if(match.getClock().getMatchHalves().equalsIgnoreCase("extra1")) {
					time = "TIE-BREAKER";
					
					for(VariousText vartext : vt) {
						if(vartext.getVariousType().equalsIgnoreCase("ScoreLineScore") && vartext.getUseThis().toUpperCase().equalsIgnoreCase(KabaddiUtil.YES)) {
							print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$MatchNumber$txt_MatchNumber*GEOM*TEXT SET " + 
									vartext.getVariousText() + "(" + match.getHomeTeamScore() + ") - " + 
									vartext.getVariousText() + "(" + match.getAwayTeamScore() + ")" + "\0");
						}
					}
				}else if(match.getClock().getMatchHalves().equalsIgnoreCase("extra2")) {
					time = "GOLDEN RAID";
				}
				break;
			default:
				if(match.getClock().getMatchHalves().equalsIgnoreCase(KabaddiUtil.FIRST)) {
					time = "1st HALF";
				}else if(match.getClock().getMatchHalves().equalsIgnoreCase(KabaddiUtil.SECOND)) {
					time = "2nd HALF";
				}else if(match.getClock().getMatchHalves().equalsIgnoreCase("half") || match.getClock().getMatchHalves().equalsIgnoreCase("full")) {
					time = match.getClock().getMatchHalves().toUpperCase() + " TIME";
				}
				break;
			}
			
			for(VariousText vartext : vt) {
				if(vartext.getVariousType().equalsIgnoreCase("LtScoreLineFooter") && vartext.getUseThis().toUpperCase().equalsIgnoreCase(KabaddiUtil.YES)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$Info$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + vartext.getVariousText() + "\0");
				}
				else if(vartext.getVariousType().equalsIgnoreCase("LtScoreLineFooter") && vartext.getUseThis().toUpperCase().equalsIgnoreCase(KabaddiUtil.NO)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$Info$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + match.getMatchIdent() 
						+ " - " + time + "\0");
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
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$MatchNumber$txt_MatchNumber*GEOM*TEXT SET " + match.getMatchIdent() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$Team1$DataGrp$Main_Base_Grp$img_Base1*TEXTURE*IMAGE SET " + base_path1 + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$Team1$DataGrp$Name$img_Text1*TEXTURE*IMAGE SET " + text_path1 + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$Team1$Mascot$Img_Mascot*TEXTURE*IMAGE SET " + mascot_left_path + match.getHomeTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$Team1$DataGrp$Name$txt_TeamName*GEOM*TEXT SET " + match.getHomeTeam().getTeamName1() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$Team2$DataGrp$Main_Base_Grp$img_Base1*TEXTURE*IMAGE SET " + base_path1 + match.getAwayTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$Team2$DataGrp$Name$img_Text1*TEXTURE*IMAGE SET " + text_path1 + match.getAwayTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$Team2$Mascot$Img_Mascot*TEXTURE*IMAGE SET " + mascot_right_path + match.getAwayTeam().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$Team2$DataGrp$Name$txt_TeamName*GEOM*TEXT SET " + match.getAwayTeam().getTeamName1() + "\0");
			
			for(VariousText vartext : vt) {
				if(vartext.getVariousType().equalsIgnoreCase("LtMatchIdentFooter") && vartext.getUseThis().toUpperCase().equalsIgnoreCase(KabaddiUtil.YES)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$Info$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + vartext.getVariousText() + "\0");
				}
				else if(vartext.getVariousType().equalsIgnoreCase("LtMatchIdentFooter") && vartext.getUseThis().toUpperCase().equalsIgnoreCase(KabaddiUtil.NO)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$Info$Side" + whichSide + "$txt_Info*GEOM*TEXT SET SPORTS UNIVERSITY OF HARYANA\0");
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
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$MatchNumber$txt_MatchNumber*GEOM*TEXT SET " + 
					(fixture.getMatchnumber() < 10 ? "MATCH " + fixture.getMatchnumber() : fixture.getMatchfilename().toUpperCase()) + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$Team1$DataGrp$Main_Base_Grp$img_Base1*TEXTURE*IMAGE SET " + base_path1 + fixture.getHome_Team().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$Team1$DataGrp$Name$img_Text1*TEXTURE*IMAGE SET " + text_path1 + fixture.getHome_Team().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$Team1$Mascot$Img_Mascot*TEXTURE*IMAGE SET " + mascot_left_path + fixture.getHome_Team().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$Team1$DataGrp$Name$txt_TeamName*GEOM*TEXT SET " + fixture.getHome_Team().getTeamName1() + "\0");
			
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$Team2$DataGrp$Main_Base_Grp$img_Base1*TEXTURE*IMAGE SET " + base_path1 + fixture.getAway_Team().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$Team2$DataGrp$Name$img_Text1*TEXTURE*IMAGE SET " + text_path1 + fixture.getAway_Team().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$Team2$Mascot$Img_Mascot*TEXTURE*IMAGE SET " + mascot_right_path + fixture.getAway_Team().getTeamBadge() + "\0");
			print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$Team2$DataGrp$Name$txt_TeamName*GEOM*TEXT SET " + fixture.getAway_Team().getTeamName1() + "\0");
			
			Calendar cal = Calendar.getInstance();
			cal.add(Calendar.DATE, +1);
			Date =  new SimpleDateFormat("dd-MM-yyyy").format(cal.getTime());
			if(fixture.getDate().equalsIgnoreCase(Date)) {
				print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$Info$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + (data.toUpperCase().equalsIgnoreCase("WITH_TIME") ? 
						"TOMORROW " + "AT " + fixture.getTime() : "TOMORROW" ) + " - SPORTS UNIVERSITY OF HARYANA\0");
			}else {
				cal.add(Calendar.DATE, -1);
				Date =  new SimpleDateFormat("dd-MM-yyyy").format(cal.getTime());
				if(fixture.getDate().equalsIgnoreCase(Date)) {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$Info$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + (data.toUpperCase().equalsIgnoreCase("WITH_TIME") ? 
							"COMING UP AT " + fixture.getTime() : "COMING UP NEXT" ) + "\0");
				}else {
					print_writer.println("-1 RENDERER*FRONT_LAYER*TREE*$gfx_Ident$Out$Main$Ident$Info$Side" + whichSide + "$txt_Info*GEOM*TEXT SET " + 
							KabaddiFunctions.ordinal(Integer.valueOf(fixture.getDate().split("-")[0].replaceFirst("0", ""))) + " " 
							+ Month.of(Integer.valueOf(fixture.getDate().split("-")[1])) + (data.toUpperCase().equalsIgnoreCase("WITH_TIME") ? " AT " 
							+ fixture.getTime() : "") + " - SPORTS UNIVERSITY OF HARYANA\0");
				}
			}
		}
	}
	
	public void ChangeOnGraphic(PrintWriter print_writer, String whichGraphic, String Command, int which_side) throws InterruptedException {
		switch (Command.toUpperCase()) {
		case "IN":
			switch (whichGraphic.toUpperCase()) {
			case "FF_HOME_PLAYERPROFILE": case "FF_AWAY_PLAYERPROFILE": case "POINTS_TABLE": case "FF_SQUAD":
			case "FF_TEAM_SQUAD": case "FF_PHASE": case "FF_TEAM_SUB":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$Change START\0");
				break;
			case "FF_TEAM_LINEUP":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Playing7_Single$Change START\0");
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
			case "PLAYER_TACKLE_IN_MATCH": case "PLAYER_RAID_IN_MATCH": case "PLAYER_ALL_ROUND_IN_MATCH":
			case "THIS_SERIES_STATS_HOME": case "THIS_SERIES_SUPER_RAIDS_TACKLES":
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_LowerThird$Header START \0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_LowerThird$Base START \0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_LowerThird$PlayerStat START \0");
				break;
				
			case "NAMESUPER_DB": case "NAMESUPER_PLAYER_HOME": case "NAMESUPER_PLAYER_AWAY": case "LT_GRAPHICS":
			case "NAMESUPER_CARD":	
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_NameSuper$Base START \0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_NameSuper$NameSuper START \0");
				switch (whichGraphic.toUpperCase()) {
				case "NAMESUPER_CARD":
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_NameSuper$Cards START\0");
					break;
				}
				break;
			case "STAFF":	
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_NameSuper$Base START \0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_NameSuper$NameSuper START \0");
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_NameSuper$Logo START \0");
				switch (whichGraphic.toUpperCase()) {
				case "NAMESUPER_CARD":
					print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_NameSuper$Cards START\0");
					break;
				}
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
			case "FF_HOME_PLAYERPROFILE": case "FF_AWAY_PLAYERPROFILE": case "POINTS_TABLE": case "FF_SQUAD":
			case "FF_TEAM_SQUAD": case "FF_PHASE": case "FF_TEAM_SUB":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$Change SHOW 0.0\0");
				TimeUnit.MILLISECONDS.sleep(500);
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Anim_Fullframes$In_Out SHOW 3.240\0");
				break;
			case "FF_TEAM_LINEUP":
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Playing7_Single$Change SHOW 0.0\0");
				TimeUnit.MILLISECONDS.sleep(500);
				print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Playing7_Single$In_Out SHOW 11.820\0");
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
			case "PLAYER_TACKLE_IN_MATCH": case "PLAYER_RAID_IN_MATCH": case "PLAYER_ALL_ROUND_IN_MATCH":
			case "THIS_SERIES_STATS_HOME": case "THIS_SERIES_SUPER_RAIDS_TACKLES":
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_LowerThird SHOW 0.0 \0");
				break;
				
			case "NAMESUPER_PLAYER_HOME": case "NAMESUPER_PLAYER_AWAY": case "NAMESUPER_DB": case "LT_GRAPHICS": case "STAFF":
			case "NAMESUPER_CARD":	
				print_writer.println("-1 RENDERER*FRONT_LAYER*STAGE*DIRECTOR*Change_NameSuper SHOW 0.0 \0");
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
		case "FF_TEAM_SUB":
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			TimeUnit.MILLISECONDS.sleep(1000);
			
			populateFFTeamSub(print_writer,data.split(",")[0], match, config, 1, kabaddiService);
			
			TimeUnit.MILLISECONDS.sleep(1000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
		case "FF_HOME_PLAYERPROFILE": case "FF_AWAY_PLAYERPROFILE":
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			TimeUnit.MILLISECONDS.sleep(1000);
			
			populateFFPlayerProfile(print_writer,pastAndCurrMatchData,data.split(",")[0], Integer.valueOf(data.split(",")[1]), 
					data.split(",")[2], data.split(",")[3],data.split(",")[4],data.split(",")[5], match, config, 1, kabaddiService);
			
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
		case "FF_TEAM_SQUAD":
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			TimeUnit.MILLISECONDS.sleep(1000);
			
			populateFFSquadMain(print_writer,data.split(",")[0],Integer.valueOf(data.split(",")[1]), match, config, 1, kabaddiService);
			
			TimeUnit.MILLISECONDS.sleep(1000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
		case "FF_PHASE":
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			TimeUnit.MILLISECONDS.sleep(1000);
			
			populateFFPhase(print_writer, match, config);
			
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
			populatePointsTableMini(print_writer, data.split(",")[0],data.split(",")[1],league_table.getLeagueTeams(),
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
			new_league_table = KabaddiFunctions.PointsTableAsStanding(main_league_table.getLeagueTeams(), match, KabaddiUtil.KCL); 
			
			populatePointsTableStanding(print_writer, data.split(",")[0], old_league_table.getLeagueTeams(), new_league_table, match, 
					session_selected_broadcaster, kabaddiService, Integer.valueOf(data.split(",")[1]), 1);
			TimeUnit.MILLISECONDS.sleep(2000);

			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
			
		case "NAMESUPER_DB":
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);

			TimeUnit.MILLISECONDS.sleep(1800);
			
			for(NameSuper ns : kabaddiService.getNameSupers()) {
				  if(ns.getNamesuperId() == Integer.valueOf(data.split(",")[1])) {
						populateNameSuperDB(print_writer, data.split(",")[0],ns, match, session_selected_broadcaster,1);
				  }
			}
			TimeUnit.MILLISECONDS.sleep(2000);

			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break; 
		case "LT-LEADERBOARD":
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			TimeUnit.MILLISECONDS.sleep(1800);
			
			populateLtLeaderBoard(print_writer,pastAndCurrMatchData,data.split(",")[0],data.split(",")[1],data.split(",")[2], match, 
					kabaddiService, config, 1);
			
			TimeUnit.MILLISECONDS.sleep(2000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
		case "LT_TODAY_TOP_PERFORMER":
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			TimeUnit.MILLISECONDS.sleep(1800);
			
			populateLtLeaderBoard(print_writer,pastAndCurrMatchData,data.split(",")[0],data.split(",")[1],data.split(",")[2], match, 
					kabaddiService, config, 1);
			
			TimeUnit.MILLISECONDS.sleep(2000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;	
		case "THIS_SERIES_SUPER_RAIDS_TACKLES":
			which_graphics_onscreen = "THIS_SERIES_SUPER_RAIDS_TACKLES";
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			TimeUnit.MILLISECONDS.sleep(1800);
			
			populateThisSeriesStats(print_writer,pastAndCurrMatchData, data.split(",")[0], Integer.valueOf(data.split(",")[1]), data.split(",")[2],
					data.split(",")[3],data.split(",")[4], match, session_selected_broadcaster, kabaddiService, config, "POPULATE-L3-THIS_SERIES_SUPER_RAIDS_TACKLES", 1);
			
			TimeUnit.MILLISECONDS.sleep(2000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
			
		case "THIS_SERIES_STATS_HOME":
			which_graphics_onscreen = "THIS_SERIES_STATS_HOME";
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			TimeUnit.MILLISECONDS.sleep(1800);
			
			populateThisSeriesStats(print_writer,pastAndCurrMatchData, data.split(",")[0], Integer.valueOf(data.split(",")[1]),
					data.split(",")[2],data.split(",")[3],data.split(",")[4], match, session_selected_broadcaster, kabaddiService, config, "POPULATE-L3-THIS_SERIES_HOME", 1);
			
			TimeUnit.MILLISECONDS.sleep(2000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
		case "NAMESUPER_PLAYER_HOME":
			
			which_graphics_onscreen = "NAMESUPER_PLAYER_HOME";
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			TimeUnit.MILLISECONDS.sleep(1800);
		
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
			populatePlayerTackle(print_writer, data.split(",")[0],Integer.valueOf(data.split(",")[1]), data.split(",")[2],data.split(",")[3], 
					kabaddiService.getAllPlayer(), match,session_selected_broadcaster,kabaddiService,config, 1);
			
			TimeUnit.MILLISECONDS.sleep(2000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
		case "PLAYER_RAID_IN_MATCH":
			which_graphics_onscreen = "PLAYER_RAID_IN_MATCH";
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			
			TimeUnit.MILLISECONDS.sleep(1800);
			populatePlayerRaid(print_writer, data.split(",")[0],Integer.valueOf(data.split(",")[1]),data.split(",")[2],data.split(",")[3], 
					kabaddiService.getAllPlayer(), match,session_selected_broadcaster,kabaddiService,config, 1);
			
			TimeUnit.MILLISECONDS.sleep(2000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;	
		case "PLAYER_ALL_ROUND_IN_MATCH":
			which_graphics_onscreen = "PLAYER_ALL_ROUND_IN_MATCH";
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			
			TimeUnit.MILLISECONDS.sleep(1800);
			populatePlayerAllRound(print_writer, data.split(",")[0],Integer.valueOf(data.split(",")[1]), data.split(",")[2],data.split(",")[3], 
					kabaddiService.getAllPlayer(), match,session_selected_broadcaster,kabaddiService,config, 1);
			
			TimeUnit.MILLISECONDS.sleep(2000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
		case "LT-MATCHID":
			which_graphics_onscreen = "LT-MATCHID";
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			
			populateLtMatchId(print_writer,data.split(",")[0], match, session_selected_broadcaster,
					kabaddiService.getVariousTexts(),1);
			
			TimeUnit.MILLISECONDS.sleep(2000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
		case "LT_MATCH_PROMO":
			which_graphics_onscreen = "LT_MATCH_PROMO";
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			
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
			
			populateLtScoreLine(print_writer,data.split(",")[0], match, session_selected_broadcaster,
					kabaddiService.getVariousTexts(),1);
			
			TimeUnit.MILLISECONDS.sleep(2000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
		case "NAMESUPER_CARD":
			which_graphics_onscreen = "NAMESUPER_CARD";
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			
			TimeUnit.MILLISECONDS.sleep(1800);
			
			populateNameSuperCard(print_writer, Integer.valueOf(data.split(",")[1]), data.split(",")[2], Integer.valueOf(data.split(",")[3]),
					data.split(",")[4], match, session_selected_broadcaster,kabaddiService,1,config);
			
			TimeUnit.MILLISECONDS.sleep(2000);
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "CHANGE_ON", 1);
			break;
		case "STAFF":
			which_graphics_onscreen = "STAFF";
			ChangeOnGraphic(print_writer, which_graphics_onscreen, "IN", 0);
			
			TimeUnit.MILLISECONDS.sleep(1800);
			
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
		case KabaddiUtil.KCL:
			if(whichside == 1) {
				switch(whichgraphic.toUpperCase()) {
				case "PLAYER_TACKLE_IN_MATCH": case "PLAYER_RAID_IN_MATCH": case "PLAYER_ALL_ROUND_IN_MATCH": case "THIS_SERIES_STATS_HOME": case "THIS_SERIES_SUPER_RAIDS_TACKLES":
				case "PLAYER_LAST_FIVE_RAID_IN_MATCH":
					if(scorebug.isScorebug_on_screen()) {
						previewCommands = "ShiftForAnalytics 0.800 ";
					}
					previewCommands = previewCommands + "anim_LowerThird$In_Out$Essentials$In 1.400 anim_LowerThird$In_Out$Header$In 0.740 anim_LowerThird$In_Out$Base$PlayerStat$In 0.740 ";
					
					switch (whichgraphic.toUpperCase()) {
					case "PLAYER_LAST_FIVE_RAID_IN_MATCH":
						previewCommands = previewCommands + "anim_LowerThird$In_Out$Last_5Matches$In 1.500";
						break;
					default:
						previewCommands = previewCommands + "anim_LowerThird$In_Out$PlayerStat$In 1.500";
						break;
					}
					break;
				
				case "NAMESUPER_DB": case "NAMESUPER_PLAYER_HOME": case "NAMESUPER_PLAYER_AWAY": case "STAFF": case "NAMESUPER-CARD": case "LT_GRAPHICS": 
					if(scorebug.isScorebug_on_screen()) {
						previewCommands = "ShiftForAnalytics 0.800 ";
					}
					previewCommands = previewCommands + "anim_NameSuper$In_Out$Essentials$In 1.400 anim_NameSuper$In_Out$Base$PlayerStat$In 0.740 "
							+ "anim_NameSuper$In_Out$NameSuper$In 1.500";
					break;
				case "SUB":
					if(scorebug.isScorebug_on_screen()) {
						previewCommands = "ShiftForAnalytics 0.800 ";
					}
					previewCommands = previewCommands + "anim_Substitues$In_Out$Essentials$In 1.400 anim_Substitues$In_Out$Header$In 0.740 anim_Substitues$In_Out$Base$PlayerStat$In 0.740 "
							+ "anim_Substitues$In_Out$Logo$In 0.900 anim_Substitues$In_Out$NameSuper$In 1.500";
					break;
				case "LT-MATCHID": case "LT_MATCH_PROMO": case "LT-SCORELINE":
					previewCommands = "anim_LtIdent$In_Out 1.500 anim_LtIdent$In_Out$In 1.400";
					break;
				case "LT-LEADERBOARD": case "LT_TODAY_TOP_PERFORMER":
					previewCommands = "Push 1.000 anim_LeaderBoard$In_Out 1.500 anim_LeaderBoard$In_Out$In 1.500";
					break;
				case "SUPER_POINT":
					if(scorebug.isScorebug_on_screen()) {
						previewCommands = "ShiftForAnalytics 0.800 ";
					}
					previewCommands = previewCommands + "anim_SuperPoints$In_Out$In 2.800";
					break;
				case "MINI_POINTS_TABLE": case "MINI_AS_STANDING":
					previewCommands = "Push 1.000 Shrink 1.000 AsItStands$In_Out 1.260 AsItStands$In_Out$In 1.240 AsItStands$In_Out$In$Data_All 1.240";
					break;
				}
			}else if(whichside == 2){
				switch (whichgraphic.toUpperCase()) {
				case "PLAYER_TACKLE_IN_MATCH": case "PLAYER_RAID_IN_MATCH": case "PLAYER_ALL_ROUND_IN_MATCH": case "THIS_SERIES_STATS_HOME": case "THIS_SERIES_SUPER_RAIDS_TACKLES":
					if(scorebug.isScorebug_on_screen()) {
						previewCommands = "ShiftForAnalytics 0.800 ";
					}
					previewCommands = previewCommands + "Change_LowerThird$Header 0.500 Change_LowerThird$Base 0.500 Change_LowerThird$PlayerStat 1.000 "
							+ "Change_LowerThird$PlayerStat$Change_Out 1.000 Change_LowerThird$PlayerStat$Change_In 1.000";
					break;
				
				case "NAMESUPER_DB": case "NAMESUPER_PLAYER_HOME": case "NAMESUPER_PLAYER_AWAY": case "LT_GRAPHICS": case "STAFF": case "NAMESUPER-CARD": 
					if(scorebug.isScorebug_on_screen()) {
						previewCommands = "ShiftForAnalytics 0.800 ";
					}
					previewCommands = previewCommands + "Change_NameSuper$Base 0.500 Change_NameSuper$NameSuper 1.000 Change_NameSuper$NameSuper$Change_Out 0.500 "
							+ "Change_NameSuper$NameSuper$Change_In 1.000";
					
					switch (whichgraphic.toUpperCase()) {
					case "NAMESUPER-CARD":
						previewCommands = previewCommands + " Change_NameSuper$Cards 0.500";
						break;
					}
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
		print_writer.println("-1 RENDERER*STAGE*DIRECTOR*Switch SHOW 0.0\0");
		
		switch (config.getBroadcaster().toUpperCase()) {
		case KabaddiUtil.KCL:
			if(whichside == 1) {
				switch(whichgraphic.toUpperCase()) {
				case "FF_MATCHID": case "FF_SCORELINE": case "FF_MATCH_PROMO": case "FF_MATCHSTATS": case "FF_TEAMS": case "LEADERBOARD": case "TODAY_TOP_PERFORMER":
				case "FF_DOUBLE_TEAMS": case "FF_SUBSTITUTES": case "FF_SQUAD": case "FF_TEAM_LINEUP": case "FF_HOME_PLAYERPROFILE": case "FF_AWAY_PLAYERPROFILE":
				case "POINTS_TABLE": case "FF_TEAM_SQUAD": case "FF_PHASE": case "FF_TEAM_SUB":
					
//					previewCommands = "Switch 0.0 Anim_Fullframes$In_Out$Essentials 3.240 "
//							+ "Anim_Fullframes$In_Out$Essentials$In 2.360 Anim_Fullframes$In_Out$Bottom_Info 3.240 Anim_Fullframes$In_Out$Bottom_Info$In 3.040 "
//							+ "Anim_Fullframes$In_Out$Front 3.240 Anim_Fullframes$In_Out$Front$In 2.600 ";

					previewCommands = "Anim_Fullframes$In_Out$Essentials 3.240 "
							+ "Anim_Fullframes$In_Out$Essentials$In 2.360 Anim_Fullframes$In_Out$Bottom_Info 3.240 Anim_Fullframes$In_Out$Bottom_Info$In 3.040 "
							+ "Anim_Fullframes$In_Out$Front 3.240 Anim_Fullframes$In_Out$Front$In 2.600 ";

					switch(whichgraphic.toUpperCase()) {
					case "FF_MATCHID": case "FF_SCORELINE": case "FF_MATCH_PROMO":
						previewCommands = previewCommands + "Anim_Fullframes$In_Out$MatchID 3.240 Anim_Fullframes$In_Out$MatchID$In 3.080 "
								+ "Anim_Fullframes$In_Out$MatchID$In$Data_All 3.080";
						break;
					case "FF_MATCHSTATS":
						previewCommands = previewCommands + "Anim_Fullframes$In_Out$Summary 3.240 "
								+ "Anim_Fullframes$In_Out$Summary$In 3.160 Anim_Fullframes$In_Out$Summary$In$Data_All 3.160";
						break;
					case "FF_TEAMS":
						previewCommands = previewCommands + "Anim_Fullframes$In_Out$Teams 3.240 Anim_Fullframes$In_Out$Teams$In 2.960 "
								+ "Anim_Fullframes$In_Out$Teams$In$Data_All 2.960";
						break;
					case "FF_TEAM_SUB":
						previewCommands = previewCommands + "Anim_Fullframes$In_Out$Subs_Single 3.240 Anim_Fullframes$In_Out$Subs_Single$In 3.160 "
								+ "Anim_Fullframes$In_Out$Subs_Single$In$Data_All 3.160";
						break;
					case "LEADERBOARD":
						if(which_gfx.equalsIgnoreCase("TOP_3")) {
							previewCommands = previewCommands + "Anim_Fullframes$In_Out$Top3 3.240 Anim_Fullframes$In_Out$Top3$In 3.140 "
									+ "Anim_Fullframes$In_Out$Top3$In$Data_All 3.140";
						}else {
							previewCommands = previewCommands + "Anim_Fullframes$In_Out$Top5 3.240 Anim_Fullframes$In_Out$Top5$In 3.160 "
									+ "Anim_Fullframes$In_Out$Top5$In$Data_All 3.160";
						}
						break;
					case "TODAY_TOP_PERFORMER":
						if(which_gfx.equalsIgnoreCase("TOP_3")) {
							previewCommands = previewCommands + "Anim_Fullframes$In_Out$Top3 3.240 Anim_Fullframes$In_Out$Top3$In 3.140 "
									+ "Anim_Fullframes$In_Out$Top3$In$Data_All 3.140";
						}else {
							previewCommands = previewCommands + "Anim_Fullframes$In_Out$Top5 3.240 Anim_Fullframes$In_Out$Top5$In 3.160 "
									+ "Anim_Fullframes$In_Out$Top5$In$Data_All 3.160";
						}
						break;	
					case "FF_DOUBLE_TEAMS": case "FF_SUBSTITUTES": case "FF_SQUAD":
						previewCommands = previewCommands + "Anim_Fullframes$In_Out$Playing7 3.240 Anim_Fullframes$In_Out$Playing7$In 3.160 "
								+ "Anim_Fullframes$In_Out$Playing7$In$Data_All 3.160";
						break;
//					case "FF_SUBSTITUTES": case "FF_SQUAD":
//						previewCommands = previewCommands + "Anim_Fullframes$In_Out$Squad_Individual 1.700 Anim_Fullframes$In_Out$Squad_Individual$In 1.540";
//						break;
					case "FF_TEAM_SQUAD":
						previewCommands = previewCommands + "Anim_Fullframes$In_Out$Squad 3.240 "
								+ "Anim_Fullframes$In_Out$Squad$In 3.140 Anim_Fullframes$In_Out$Squad$In$Data_All 3.140";
						break;
					case "FF_PHASE":
						previewCommands = previewCommands + "Anim_Fullframes$In_Out$PhaseWise 3.240 "
								+ "Anim_Fullframes$In_Out$PhaseWise$In 3.180";
						break;
					case "FF_HOME_PLAYERPROFILE": case "FF_AWAY_PLAYERPROFILE":
						previewCommands = previewCommands + "Anim_Fullframes$In_Out$Profile 3.240 "
								+ "Anim_Fullframes$In_Out$Profile$In 3.140 Anim_Fullframes$In_Out$Profile$In$Data_All 3.140";
						break;
					case "FF_TEAM_LINEUP":
						previewCommands = previewCommands + "Playing7_Single$In_Out 11.820 "
								+ "Playing7_Single$In_Out$Playing7_Single 11.820 Playing7_Single$In_Out$Playing7_Single$In 11.000";
						break;
					case "POINTS_TABLE":
						previewCommands = previewCommands + "Anim_Fullframes$In_Out$PointsTable 3.240 Anim_Fullframes$In_Out$PointsTable$In 3.120 "
								+ "Anim_Fullframes$In_Out$PointsTable$In$Data_All 3.120";
						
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
			
			print_writer.println("-1 RENDERER PREVIEW SCENE*/Default/Fullframes C:/Temp/Preview.tga " + previewCommands + "\0");
			
			break;
		}
	}
	
	public List<String> processPhaseData(Match match)
	{
		List<String> phased = new ArrayList<String>();
		for(com.kabaddi.model.Phase phase : match.getApi_Match().getPhase()) {
			for(PlayByTeams team : phase.getTeam()) {
				phased.add(String.valueOf(team.getTotal_points()));
			}
		}
		return phased;
	}
}
