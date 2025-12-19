package za.gov.dedect.workflow.rest.config;

public final class ApiInfo {
	
    private static final String version = "0.0.1";

    private static final String vendor = "application/vnd.gpaa.pe";    
    public static final String APPLICATION_JSON_VALUE =vendor+"+json"+"; version="+version;
    public static final String APPLICATION_XML_VALUE =vendor+"+xml"+"; version="+version;
    
    public static final String getVersion(){
        return version;
    }

    public static final String getVersionMime(String mime){
        return String.format(vendor+"+%s; version=%s",mime,version);
    }

}
