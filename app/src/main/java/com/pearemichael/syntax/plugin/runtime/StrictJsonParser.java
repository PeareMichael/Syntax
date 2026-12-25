package com.pearemichael.syntax.plugin.runtime;

import org.json.JSONException;
import org.json.JSONTokener;
import org.json.JSONObject;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

/** Bounded JSON preflight that rejects duplicate decoded object keys before org.json parsing. */
public final class StrictJsonParser {
    private static final Pattern NUMBER=Pattern.compile("-?(?:0|[1-9][0-9]*)(?:\\.[0-9]+)?(?:[eE][+-]?[0-9]+)?");
    private final String source;
    private int index;
    private StrictJsonParser(String source){this.source=source;}
    public static JSONObject parseObject(String source,int maxBytes)throws JSONException{
        if(source==null||maxBytes<1||source.getBytes(StandardCharsets.UTF_8).length>maxBytes)
            throw new JSONException("JSON message exceeds size limit");
        StrictJsonParser parser=new StrictJsonParser(source);
        parser.value(0);parser.space();
        if(parser.index!=source.length())throw new JSONException("Trailing JSON content");
        Object parsed=new JSONTokener(source).nextValue();
        if(!(parsed instanceof JSONObject))throw new JSONException("JSON root must be an object");
        return (JSONObject)parsed;
    }
    private void value(int depth)throws JSONException{
        if(depth>16)throw new JSONException("JSON nesting limit exceeded");
        space();if(index>=source.length())throw new JSONException("Unexpected end of JSON");
        char c=source.charAt(index);
        if(c=='{'){object(depth);return;}if(c=='['){array(depth);return;}if(c=='"'){string();return;}
        if(c=='t'){literal("true");return;}if(c=='f'){literal("false");return;}if(c=='n'){literal("null");return;}
        number();
    }
    private void object(int depth)throws JSONException{
        index++;space();if(take('}'))return;Set<String> keys=new HashSet<>();int count=0;
        while(true){space();if(index>=source.length()||source.charAt(index)!='"')throw new JSONException("Object key must be a string");
            String key=string();if(!keys.add(key))throw new JSONException("Duplicate JSON object key");if(++count>256)throw new JSONException("Too many object members");
            space();expect(':');value(depth+1);space();if(take('}'))return;expect(',');
        }
    }
    private void array(int depth)throws JSONException{
        index++;space();if(take(']'))return;int count=0;
        while(true){if(++count>256)throw new JSONException("Too many array members");value(depth+1);space();if(take(']'))return;expect(',');}
    }
    private String string()throws JSONException{
        int start=index;expect('"');
        while(index<source.length()){
            char c=source.charAt(index++);
            if(c=='"'){
                String token=source.substring(start,index);
                Object decoded=new JSONTokener(token).nextValue();
                if(!(decoded instanceof String))throw new JSONException("Invalid JSON string");
                return (String)decoded;
            }
            if(c<' ')throw new JSONException("Control character in JSON string");
            if(c=='\\'){
                if(index>=source.length())throw new JSONException("Incomplete JSON escape");
                char e=source.charAt(index++);
                if(e=='u'){for(int n=0;n<4;n++){if(index>=source.length()||Character.digit(source.charAt(index++),16)<0)throw new JSONException("Invalid Unicode escape");}}
                else if(e!='"'&&e!='\\'&&e!='/'&&e!='b'&&e!='f'&&e!='n'&&e!='r'&&e!='t')throw new JSONException("Invalid JSON escape");
            }
        }
        throw new JSONException("Unterminated JSON string");
    }
    private void number()throws JSONException{
        java.util.regex.Matcher m=NUMBER.matcher(source);m.region(index,source.length());
        if(!m.lookingAt())throw new JSONException("Invalid JSON value");
        index=m.end();
    }
    private void literal(String expected)throws JSONException{
        if(!source.startsWith(expected,index))throw new JSONException("Invalid JSON literal");index+=expected.length();
    }
    private void space(){while(index<source.length()){char c=source.charAt(index);if(c==' '||c=='\n'||c=='\r'||c=='\t')index++;else break;}}
    private boolean take(char c){if(index<source.length()&&source.charAt(index)==c){index++;return true;}return false;}
    private void expect(char c)throws JSONException{if(!take(c))throw new JSONException("Expected JSON delimiter");}
}
