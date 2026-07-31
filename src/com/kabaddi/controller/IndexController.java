package com.kabaddi.controller;

import java.io.File;
import java.io.FileFilter;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import com.kabaddi.model.Api_pre_match;
import com.kabaddi.model.Clock;
import com.kabaddi.model.Configurations;
import com.kabaddi.model.Event;
import com.kabaddi.model.EventFile;
import com.kabaddi.model.Ground;
import com.kabaddi.model.Match;
import com.kabaddi.model.Player;
import com.kabaddi.model.PlayerPreMatchData;
import com.kabaddi.model.Team;
import com.kabaddi.service.KabaddiService;
import com.kabaddi.util.KabaddiFunctions;
import com.kabaddi.util.KabaddiUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kabaddi.broadcaster.GIPKL;
import com.kabaddi.broadcaster.KCL;
import com.kabaddi.broadcaster.UPKL;
import com.kabaddi.broadcaster.AKL;
import com.kabaddi.containers.Scene;
import com.kabaddi.containers.ScoreBug;
import com.kabaddi.containers.Container;

@Controller
public class IndexController 
{
	@Autowired
	KabaddiService kabaddiService;
	
	public static String expiry_date = "2026-12-31";
	public static String current_date = "";
	public static String error_message = "";
	public static UPKL this_upkl = new UPKL();
	public static AKL this_akl = new AKL();
	public static KCL this_kcl = new KCL();
	public static GIPKL this_gipkl = new GIPKL();
	public static Match session_match;
	public static EventFile session_event;
	public static Api_pre_match api_pre_match;
	public static String prematch_name;
	public static Clock session_clock = new Clock();
	public static Configurations session_configurations;
	public static  Match SwapMatch = new Match();
	public static  long TimeStamp =0;
	List<PlayerPreMatchData> playerPreMatchDataList;
	List<Player> allPlayers = new ArrayList<Player>();
	List<Team> allTeams = new ArrayList<Team>();
	List<Ground> allGrounds = new ArrayList<Ground>();
	
	List<Scene> session_selected_scenes = new ArrayList<Scene>();
	public static String session_selected_broadcaster;
	public static String session_selected_preview;
	public static Socket session_socket;
	public static List<PrintWriter> print_writers;
	public ObjectMapper objectMapper = new ObjectMapper(); 
	
	@RequestMapping(value = {"/","/initialise"}, method={RequestMethod.GET,RequestMethod.POST}) 
	public String initialisePage(ModelMap model) throws JAXBException, IOException, ParseException 
	{		
		if(current_date == null || current_date.isEmpty()) {
			current_date = KabaddiFunctions.getOnlineCurrentDate();
		}
		model.addAttribute("session_viz_scenes", new File(KabaddiUtil.KABADDI_DIRECTORY + 
				KabaddiUtil.SCENES_DIRECTORY).listFiles(new FileFilter() {
			@Override
		    public boolean accept(File pathname) {
		        String name = pathname.getName().toLowerCase();
		        return name.endsWith(".via") && pathname.isFile();
		    }
		}));

		model.addAttribute("match_files", new File(KabaddiUtil.KABADDI_DIRECTORY 
				+ KabaddiUtil.MATCHES_DIRECTORY).listFiles(new FileFilter() {
			@Override
		    public boolean accept(File pathname) {
		        String name = pathname.getName().toLowerCase();
		        return name.endsWith(".json") && pathname.isFile();
		    }
		}));
		
		model.addAttribute("configuration_files", new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.CONFIGURATIONS_DIRECTORY).listFiles(new FileFilter() {
			@Override
		    public boolean accept(File pathname) {
		        String name = pathname.getName().toLowerCase();
		        return name.endsWith(".xml") && pathname.isFile();
		    }
		}));
		
		if(new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.CONFIGURATIONS_DIRECTORY + KabaddiUtil.OUTPUT_XML).exists()) {
			session_configurations = (Configurations)JAXBContext.newInstance(Configurations.class).createUnmarshaller().unmarshal(
				new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.CONFIGURATIONS_DIRECTORY + KabaddiUtil.OUTPUT_XML));
		} else {
			session_configurations = new Configurations();
			JAXBContext.newInstance(Configurations.class).createMarshaller().marshal(session_configurations, 
				new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.CONFIGURATIONS_DIRECTORY + KabaddiUtil.OUTPUT_XML));
		}
		allPlayers = kabaddiService.getAllPlayer();
		allTeams = kabaddiService.getTeams();
		allGrounds = kabaddiService.getGrounds();
		
		model.addAttribute("session_configurations",session_configurations);
	
		return "initialise";
	}
	
	@RequestMapping(value = {"/match"}, method = {RequestMethod.POST,RequestMethod.GET})
	public String kabaddiMatchPage(ModelMap model, 
			@RequestParam(value = "selectedBroadcaster", required = false, defaultValue = "") String selectedBroadcaster,
			@RequestParam(value = "vizIPAddress", required = false, defaultValue = "") String vizIPAddresss,
			@RequestParam(value = "preMatchName", required = false, defaultValue = "") String preMatchName,
			@RequestParam(value = "vizPortNumber", required = false, defaultValue = "") int vizPortNumber,
			@RequestParam(value = "primaryVariousOptions", required = false, defaultValue = "") String primaryVariousOptions,
			@RequestParam(value = "vizSecondaryIPAddress", required = false, defaultValue = "") String vizSecondaryIPAddress,
			@RequestParam(value = "vizSecondaryPortNumber", required = false, defaultValue = "") int vizSecondaryPortNumber,
			@RequestParam(value = "selectedPreview", required = false, defaultValue = "") String selectedPreview,
			@RequestParam(value = "vizScene", required = false, defaultValue = "") String vizScene)
			throws Exception  
	{
		if(current_date == null || current_date.isEmpty()) {
			model.addAttribute("error_message","You must be connected to the internet online");
			return "error";
		
		} else if(new SimpleDateFormat("yyyy-MM-dd").parse(expiry_date).before(new SimpleDateFormat("yyyy-MM-dd").parse(current_date))) {
			model.addAttribute("error_message","This software has expired");
			return "error";
			
		}else {
			
			model.addAttribute("match_files", new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.MATCHES_DIRECTORY).listFiles(new FileFilter() {
				@Override
			    public boolean accept(File pathname) {
			        String name = pathname.getName().toLowerCase();
			        return name.endsWith(".json") && pathname.isFile();
			    }
			}));

			model.addAttribute("licence_expiry_message",
				"Software licence expires on " + new SimpleDateFormat("E, dd MMM yyyy").format(
				new SimpleDateFormat("yyyy-MM-dd").parse(expiry_date)));
			
			session_match = new Match();
			session_event = new EventFile();
			api_pre_match = new Api_pre_match();
			
			if(session_event.getEvents() == null || session_event.getEvents().size() <= 0)
				session_event.setEvents(new ArrayList<Event>());
			
			session_configurations = new Configurations(selectedBroadcaster, vizIPAddresss, vizPortNumber, vizSecondaryIPAddress, vizSecondaryPortNumber, selectedPreview);
			session_configurations.setPrimaryVariousOptions(primaryVariousOptions);
			session_configurations.setPreMatchName(preMatchName);
			if(vizPortNumber != 0) {
				session_configurations.setPortNumber(Integer.valueOf(vizPortNumber));
			}

			JAXBContext.newInstance(Configurations.class).createMarshaller().marshal(session_configurations, new File(KabaddiUtil.KABADDI_DIRECTORY + 
					KabaddiUtil.CONFIGURATIONS_DIRECTORY + KabaddiUtil.OUTPUT_XML));
			
			print_writers = KabaddiFunctions.processPrintWriter(session_configurations);
			session_selected_broadcaster = selectedBroadcaster;
			session_selected_preview = selectedPreview;
			session_selected_scenes = new ArrayList<Scene>();
			
			switch (session_selected_broadcaster.toUpperCase()) {
			case KabaddiUtil.UPKL:
				session_selected_scenes.add(new Scene("/Default/Overlays",KabaddiUtil.FRONT_LAYER)); // Front layer
				session_selected_scenes.add(new Scene("/Default/FullFrames",KabaddiUtil.MIDDLE_LAYER));
				session_selected_scenes.add(new Scene("",KabaddiUtil.BACK_LAYER));
				session_selected_scenes.get(0).scene_load(print_writers.get(0), session_selected_broadcaster);
				session_selected_scenes.get(1).scene_load(print_writers.get(0), session_selected_broadcaster);
				this_upkl.scorebug = new ScoreBug();
				this_upkl.ClearAll(print_writers.get(0));
				break;
			case KabaddiUtil.AKL:
				switch(session_configurations.getPrimaryVariousOptions()) {
				case "OVERLAYS":
					session_selected_scenes.add(new Scene("/Default/Overlays",KabaddiUtil.FRONT_LAYER)); // Front layer
					session_selected_scenes.get(0).scene_load(print_writers.get(0), session_selected_broadcaster);
					break;
				case "FULL_FRAMER_OVERLAYS":
					session_selected_scenes.add(new Scene("/Default/Overlays",KabaddiUtil.FRONT_LAYER)); // Front layer
					session_selected_scenes.add(new Scene("/Default/FullFrames",KabaddiUtil.BACK_LAYER));
					session_selected_scenes.add(new Scene("",KabaddiUtil.MIDDLE_LAYER));
					session_selected_scenes.get(0).scene_load(print_writers.get(0), session_selected_broadcaster);
					session_selected_scenes.get(1).scene_load(print_writers.get(0), session_selected_broadcaster);
					break;
				}
				this_akl.scorebug = new ScoreBug();
				this_akl.ClearAll(print_writers.get(0));
				break;
			case KabaddiUtil.KCL:
				session_selected_scenes.add(new Scene("/Default/Overlays",KabaddiUtil.FRONT_LAYER)); // Front layer
				session_selected_scenes.add(new Scene("/Default/Fullframes",KabaddiUtil.MIDDLE_LAYER));
				session_selected_scenes.add(new Scene("",KabaddiUtil.BACK_LAYER));
				session_selected_scenes.get(0).scene_load(print_writers.get(0), session_selected_broadcaster);
				session_selected_scenes.get(1).scene_load(print_writers.get(0), session_selected_broadcaster);
				this_kcl.scorebug = new ScoreBug();
				this_kcl.ClearAll(print_writers.get(0));
				break;	
			case KabaddiUtil.GIPKL:
				session_selected_scenes.add(new Scene("/Default/Overlays",KabaddiUtil.FRONT_LAYER)); // Front layer
				session_selected_scenes.add(new Scene("/Default/FullFrames",KabaddiUtil.BACK_LAYER));
				session_selected_scenes.add(new Scene("",KabaddiUtil.MIDDLE_LAYER));
				session_selected_scenes.get(0).scene_load(print_writers.get(0), session_selected_broadcaster);
				session_selected_scenes.get(1).scene_load(print_writers.get(0), session_selected_broadcaster);
				this_gipkl.scorebug = new ScoreBug();
				this_gipkl.clearAll(print_writers.get(0));
				break;
			}
			
			model.addAttribute("which_keypress", "1");
			model.addAttribute("session_selected_broadcaster", session_selected_broadcaster);
			model.addAttribute("session_selected_preview", session_selected_preview);
			return "match";
		}
	}
	
	@RequestMapping(value = {"/processKabaddiProcedures.html"}, method={RequestMethod.GET,RequestMethod.POST})    
	public @ResponseBody String processKabaddiProcedures(
			@RequestParam(value = "whatToProcess", required = false, defaultValue = "") String whatToProcess,
			@RequestParam(value = "valueToProcess", required = false, defaultValue = "") String valueToProcess)
					throws Exception
	{	
		switch (whatToProcess.toUpperCase()) {
		case "READ-PREVIEW":
			Container this_container = new Container(); 
			if(session_configurations.getIpAddress().equalsIgnoreCase("LOCALHOST")) {
				this_container.setFile_data(Files.readAllBytes(Paths.get("C:\\Temp\\Preview.png")));
			}else {
				this_container.setFile_data(Files.readAllBytes(Paths.get("\\\\"+session_configurations.getIpAddress()+"\\\\c\\\\Temp\\\\Preview.png")));
			}
			this_container.setContent_type("image/PNG");
			return objectMapper.writeValueAsString(this_container).toString();
		case "TURN_ON_OR_OFF_AUDIO":
			if(valueToProcess.equalsIgnoreCase("TRUE")) {
				this_upkl.audioenabled = "TRUE";
				this_akl.audioenabled = "TRUE";
				this_kcl.audioenabled = "TRUE";
			}else {
				this_upkl.audioenabled = "FALSE";
				this_akl.audioenabled = "FALSE";
				this_kcl.audioenabled = "FALSE";
			}
			return null;
		case "TURN_ON_OR_OFF_API":
			if(valueToProcess.equalsIgnoreCase("TRUE")) {
				this_upkl.apienabled = "TRUE";
				this_akl.apienabled = "TRUE";
				this_kcl.apienabled = "TRUE";
			}else {
				this_upkl.apienabled = "FALSE";
				this_akl.apienabled = "FALSE";
				this_kcl.apienabled = "FALSE";
			}
			return objectMapper.writeValueAsString(null).toString();	
		case "SWAP_DATA":
			switch (session_selected_broadcaster) {
			case KabaddiUtil.UPKL:
				if(this_upkl.scorebug.isValue_is_swap() == false) {
					SwapMatch = KabaddiFunctions.SwapMatch(session_match);
					this_upkl.scorebug.setValue_is_swap(true);
				}else if(this_upkl.scorebug.isValue_is_swap() == true) {
					SwapMatch = session_match;
					this_upkl.scorebug.setValue_is_swap(false);
				}
			case KabaddiUtil.AKL:
				//System.out.println("OUTER - " + KabaddiFunctions.setMatchStats(session_match.getApi_Match(), session_match).toString());
				if(this_akl.scorebug.isValue_is_swap() == false) {
					SwapMatch = KabaddiFunctions.SwapMatch(session_match);
					this_akl.scorebug.setValue_is_swap(true);
				}else if(this_akl.scorebug.isValue_is_swap() == true) {
					SwapMatch = session_match;
					this_akl.scorebug.setValue_is_swap(false);
				}
			case KabaddiUtil.KCL:
				if(this_kcl.scorebug.isValue_is_swap() == false) {
					SwapMatch = KabaddiFunctions.SwapMatch(session_match);
					this_kcl.scorebug.setValue_is_swap(true);
				}else if(this_kcl.scorebug.isValue_is_swap() == true) {
					SwapMatch = session_match;
					this_kcl.scorebug.setValue_is_swap(false);
				}	
			case KabaddiUtil.GIPKL:
				if(this_gipkl.scorebug.isValue_is_swap() == false) {
					SwapMatch = KabaddiFunctions.SwapMatch(session_match);
					this_gipkl.scorebug.setValue_is_swap(true);
				}else if(this_gipkl.scorebug.isValue_is_swap() == true) {
					SwapMatch = session_match;
					this_gipkl.scorebug.setValue_is_swap(false);
				}
			}
			
			if(new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.CLOCK_JSON).exists()) {
				if(session_match != null) {
					session_match.setClock(new ObjectMapper().readValue(new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.CLOCK_JSON), Clock.class));
				}
			}
			return objectMapper.writeValueAsString(session_match).toString();
			
		case "RE_READ_API_PLAYER_DATA":
			if(playerPreMatchDataList == null) {
			    playerPreMatchDataList = new ArrayList<>();
			} else {
			    playerPreMatchDataList.clear();
			}

			playerPreMatchDataList.addAll(KabaddiFunctions.getPlayerPreMatchData(session_match, kabaddiService));
			return objectMapper.writeValueAsString(null).toString();
			
		case "RE_READ":
			session_event = new ObjectMapper().readValue(new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.EVENT_DIRECTORY +
					valueToProcess), EventFile.class);
//			session_match = new ObjectMapper().readValue(new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.MATCHES_DIRECTORY +
//					valueToProcess), Match.class);
			session_match.setEvents(session_event.getEvents());
			
			session_match = KabaddiFunctions.populateMatchVariables(new ObjectMapper().readValue (new File(KabaddiUtil.KABADDI_DIRECTORY + 
					KabaddiUtil.MATCHES_DIRECTORY + valueToProcess),Match.class), allPlayers, allTeams, allGrounds);
			
			TimeStamp = new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.MATCHES_DIRECTORY + valueToProcess).lastModified();
			
			SwapMatch = session_match;
			this_gipkl.scorebug.setValue_is_swap(false);
			this_upkl.scorebug.setValue_is_swap(false);
			this_akl.scorebug.setValue_is_swap(false);
			this_kcl.scorebug.setValue_is_swap(false);
			
			if(new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.CLOCK_JSON).exists()) {
				session_match.setClock(new ObjectMapper().readValue(new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.CLOCK_JSON), Clock.class));
			} else {
				session_match.setClock(new Clock());
			}
			
			switch (session_selected_broadcaster) {
			case KabaddiUtil.UPKL: case KabaddiUtil.GIPKL: case KabaddiUtil.KCL: case KabaddiUtil.AKL:
				session_match.setApi_Match(KabaddiFunctions.setMatchStats(session_match.getApi_Match(), session_match));
				//KabaddiFunctions.setMatch(session_match.getApi_Match(), session_match);
	//			KabaddiFunctions.setPreMatch(api_pre_match, session_match, session_selected_broadcaster, "pre-match_87m");
				System.out.println("Pre match " + prematch_name);
				KabaddiFunctions.setPreMatch(api_pre_match, session_match, session_selected_broadcaster, session_configurations.getPreMatchName());				
				session_match.setApi_PreMatch(new ArrayList<Api_pre_match>());
				session_match.getApi_PreMatch().add(api_pre_match);
				break;
			}
			return objectMapper.writeValueAsString(session_match).toString();
		case "GET-CONFIG-DATA":
			session_configurations = (Configurations)JAXBContext.newInstance(Configurations.class).createUnmarshaller().unmarshal(
				new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.CONFIGURATIONS_DIRECTORY + valueToProcess));
			
			return objectMapper.writeValueAsString(session_configurations).toString();
		case KabaddiUtil.LOAD_MATCH:
			
			session_event = new ObjectMapper().readValue(new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.EVENT_DIRECTORY +
					valueToProcess), EventFile.class);
			session_match = new ObjectMapper().readValue(new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.MATCHES_DIRECTORY +
					valueToProcess), Match.class);
			session_match.setEvents(session_event.getEvents());
			
			session_match = KabaddiFunctions.populateMatchVariables(new ObjectMapper().readValue (new File(KabaddiUtil.KABADDI_DIRECTORY + 
				KabaddiUtil.MATCHES_DIRECTORY + valueToProcess),Match.class), allPlayers, allTeams, allGrounds);
			
			TimeStamp = new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.MATCHES_DIRECTORY + valueToProcess).lastModified();
			
			switch (session_selected_broadcaster) {
			case KabaddiUtil.UPKL: case KabaddiUtil.GIPKL: case KabaddiUtil.KCL: case KabaddiUtil.AKL:
				session_match.setApi_Match(KabaddiFunctions.setMatchStats(session_match.getApi_Match(), session_match));
				System.out.println("Pre match " + prematch_name);
				KabaddiFunctions.setPreMatch(api_pre_match, session_match, session_selected_broadcaster,  session_configurations.getPreMatchName());
				session_match.setApi_PreMatch(new ArrayList<Api_pre_match>());
				session_match.getApi_PreMatch().add(api_pre_match);
				break;
			}
			
			SwapMatch = session_match;
			this_gipkl.scorebug.setValue_is_swap(false);
			this_upkl.scorebug.setValue_is_swap(false);
			this_akl.scorebug.setValue_is_swap(false);
			this_kcl.scorebug.setValue_is_swap(false);
			
			if(new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.CLOCK_JSON).exists()) {
				session_match.setClock(new ObjectMapper().readValue(new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.CLOCK_JSON), Clock.class));
			} else {
				session_match.setClock(new Clock());
			}
			
			if(playerPreMatchDataList == null) {
			    playerPreMatchDataList = new ArrayList<>();
			} else {
			    playerPreMatchDataList.clear();
			}

			playerPreMatchDataList.addAll(KabaddiFunctions.getPlayerPreMatchData(session_match, kabaddiService));
			return objectMapper.writeValueAsString(session_match).toString();

		case "NAMESUPER_DB_GRAPHIC_OPTIONS": case "FF_MATCH_PROMO_GRAPHIC_OPTIONS": case "EXCEL_LT_GRAPHICS_OPTION": case "LT_MATCH_PROMO_GRAPHIC_OPTIONS":
		case "INFOBAR_FREETEXT_GRAPHICS-OPTIONS": case "BUGS_DB_GRAPHIC_OPTIONS": case "FF_FULL_PLAYER_SQUAD_GRAPHIC_OPTIONS": case "STAFF_GRAPHICS-OPTIONS":
		case "FF_TEAM_SQUAD-OPTION":	
			switch (session_selected_broadcaster) {
			case KabaddiUtil.UPKL:
				return this_upkl.ProcessGraphicOption(whatToProcess,null, session_match, SwapMatch, api_pre_match, kabaddiService, print_writers.get(0), 
						session_selected_scenes, valueToProcess,session_configurations).toString();
			case KabaddiUtil.KCL:
				return this_kcl.ProcessGraphicOption(whatToProcess,null, session_match, SwapMatch, api_pre_match, kabaddiService, print_writers.get(0), 
						session_selected_scenes, valueToProcess,session_configurations).toString();	
			case KabaddiUtil.GIPKL:
				return this_gipkl.ProcessGraphicOption(whatToProcess,null, session_match, SwapMatch, api_pre_match, kabaddiService, print_writers.get(0), 
						session_selected_scenes, valueToProcess,session_configurations).toString();
			case KabaddiUtil.AKL:
				return this_akl.ProcessGraphicOption(whatToProcess,null, session_match, SwapMatch, api_pre_match, kabaddiService, print_writers.get(0), 
						session_selected_scenes, valueToProcess,session_configurations).toString();
			}
			return null;
			
		case "READ-MATCH-AND-POPULATE":
		  
			synchronized (this) {
			  
				if(session_match != null) {
					File matchFile = new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.MATCHES_DIRECTORY + session_match.getMatchFileName());
					if(matchFile.exists() && matchFile.lastModified() != TimeStamp) {
						session_match = KabaddiFunctions.populateMatchVariables(new ObjectMapper().readValue(matchFile, Match.class),
								allPlayers, allTeams, allGrounds);
						TimeStamp = matchFile.lastModified();
					}
					
				//Read In match
//				session_match.setApi_Match(KabaddiFunctions.setMatchStats(session_match.getApi_Match(), session_match));
				  
				if(this_upkl.apienabled.equalsIgnoreCase("false") || 
						this_akl.apienabled.equalsIgnoreCase("false") ||
						this_kcl.apienabled.equalsIgnoreCase("false")) {
					session_match.setApi_Match(KabaddiFunctions.setMatchStats(session_match.getApi_Match(), session_match));
				}
				
				if(new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.CLOCK_JSON).exists()) {
					if(session_match != null) {
						session_match.setClock(new ObjectMapper().readValue(new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.CLOCK_JSON), Clock.class));
					}
				}
				
				if(session_selected_broadcaster != null) {
					switch (session_selected_broadcaster) {
					case KabaddiUtil.UPKL:
						if(print_writers != null) {
							this_upkl.updateScoreBug(session_selected_scenes,kabaddiService,session_match,SwapMatch, print_writers.get(0));
						}
						if(this_upkl.scorebug.isValue_is_swap() == false) {
							SwapMatch = session_match;
						}else if(this_upkl.scorebug.isValue_is_swap() == true) {
							SwapMatch = KabaddiFunctions.SwapMatch(session_match);
						}
						break;
					case KabaddiUtil.AKL:
						if(print_writers != null) {
							this_akl.updateScoreBug(session_selected_scenes,kabaddiService,session_match,SwapMatch, print_writers.get(0));
						}
						if(this_akl.scorebug.isValue_is_swap() == false) {
							SwapMatch = session_match;
						}else if(this_akl.scorebug.isValue_is_swap() == true) {
							SwapMatch = KabaddiFunctions.SwapMatch(session_match);
						}
						break;
					case KabaddiUtil.KCL:
						if(print_writers != null) {
							this_kcl.updateScoreBug(session_selected_scenes,kabaddiService,session_match,SwapMatch, print_writers.get(0));
						}
						if(this_kcl.scorebug.isValue_is_swap() == false) {
							SwapMatch = session_match;
						}else if(this_kcl.scorebug.isValue_is_swap() == true) {
							SwapMatch = KabaddiFunctions.SwapMatch(session_match);
						}
						break;
					case KabaddiUtil.GIPKL:
						if(print_writers != null) {
							this_gipkl.updateScoreBug(session_selected_scenes,kabaddiService,session_match,SwapMatch, print_writers.get(0));
						}
						if(this_gipkl.scorebug.isValue_is_swap() == false) {
							SwapMatch = session_match;
						}else if(this_gipkl.scorebug.isValue_is_swap() == true) {
							SwapMatch = KabaddiFunctions.SwapMatch(session_match);
						}
						break;
					} 
					if(new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.CLOCK_JSON).exists()) {
						if(session_match != null) {
							session_match.setClock(new ObjectMapper().readValue(new File(KabaddiUtil.KABADDI_DIRECTORY + KabaddiUtil.CLOCK_JSON), Clock.class));
						}
					}
				  }
			  }
			  return objectMapper.writeValueAsString(session_match).toString();	 
		 }
		default:
			
			switch (session_selected_broadcaster) {
			case KabaddiUtil.UPKL:
				this_upkl.ProcessGraphicOption(whatToProcess,playerPreMatchDataList, session_match,SwapMatch, api_pre_match, kabaddiService, print_writers.get(0), 
						session_selected_scenes, valueToProcess,session_configurations);
				return objectMapper.writeValueAsString(this_upkl).toString();
			case KabaddiUtil.AKL:
				this_akl.ProcessGraphicOption(whatToProcess,playerPreMatchDataList, session_match,SwapMatch, api_pre_match, kabaddiService, print_writers.get(0), 
						session_selected_scenes, valueToProcess,session_configurations);
				return objectMapper.writeValueAsString(this_akl).toString();
			case KabaddiUtil.KCL:
				this_kcl.ProcessGraphicOption(whatToProcess,playerPreMatchDataList, session_match,SwapMatch, api_pre_match, kabaddiService, print_writers.get(0), 
						session_selected_scenes, valueToProcess,session_configurations);
				return objectMapper.writeValueAsString(this_kcl).toString();	
			case KabaddiUtil.GIPKL:
				this_gipkl.ProcessGraphicOption(whatToProcess,playerPreMatchDataList, session_match,SwapMatch, api_pre_match, kabaddiService, print_writers.get(0), 
						session_selected_scenes, valueToProcess,session_configurations);
				return objectMapper.writeValueAsString(this_gipkl).toString();
			}
			return objectMapper.writeValueAsString(session_match).toString();
		}
	}
}