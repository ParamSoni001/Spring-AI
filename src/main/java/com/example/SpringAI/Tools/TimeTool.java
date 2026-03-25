package com.example.SpringAI.Tools;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.time.ZoneId;

@Component
public class TimeTool {

    private static final Logger logger = LoggerFactory.getLogger(TimeTool.class);

    @Tool(name = "getLocalCurrentTime",description = "Get the current time in the user's timezone")
    String getCurrentLocalTime(){
        logger.info("Returning the current time in the user's timezone");
        return LocalTime
                .now()
                .toString();
    }

    @Tool(name = "getAnyLocationCurrentTime", description = "Get the current time of any location")
    String getCurrentTime(@ToolParam(
            description = "Value representing the time zone",required = true) String timeZone
            ){
        logger.info("Returning the current time in the timezone {}",timeZone);
        return LocalTime.now(ZoneId.of(timeZone)).toString();
    }

}
