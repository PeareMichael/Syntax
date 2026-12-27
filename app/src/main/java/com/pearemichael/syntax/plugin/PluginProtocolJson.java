package com.pearemichael.syntax.plugin;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Strict, bounded JSON codec for the plugin protocol transport. Rejects duplicate keys. */
public final class PluginProtocolJson {
    public static final int MAX_MESSAGE_BYTES = 64 * 1024;
    private static final int MAX_DEPTH = 16;
    private static final int MAX_MEMBERS = 256;
    private PluginProtocolJson() {}

    public static final class Request {
        public final String id, method;
        public final Map<String,Object> params;
        private Request(String id,String method,Map<String,Object> params) {
            this.id=id; this.method=method; this.params=params;
        }
    }

    public static Request parseRequest(byte[] bytes) {
        if (bytes == null || bytes.length == 0 || bytes.length > MAX_MESSAGE_BYTES)
            throw new IllegalArgumentException("Message size");
        final String source;
        try {
            source=StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException invalid) {
            throw new IllegalArgumentException("Invalid UTF-8");
        }
        Parser parser=new Parser(source);
        Object root=parser.value(0);
        parser.space();
        if(parser.pos!=source.length() || !(root instanceof Map))
            throw new IllegalArgumentException("Invalid request envelope");
        Map<?,?> map=(Map<?,?>)root;
        if(!map.keySet().equals(new java.util.HashSet<>(java.util.Arrays.asList("protocol","type","id","method","params"))))
            throw new IllegalArgumentException("Invalid request fields");
        if(!"syntax.plugin/1".equals(map.get("protocol")) || !"request".equals(map.get("type")))
            throw new IllegalArgumentException("Unsupported protocol message");
        Object id=map.get("id"), method=map.get("method"), params=map.get("params");
        if(!(id instanceof String) || !((String)id).matches("[A-Za-z0-9._-]{1,64}")
                || !(method instanceof String) || !((String)method).matches("[a-z][a-z0-9]*(?:[._-][a-z0-9]+)*")
                || !(params instanceof Map)) throw new IllegalArgumentException("Invalid request values");
        @SuppressWarnings("unchecked") Map<String,Object> typed=(Map<String,Object>)params;
        return new Request((String)id,(String)method,typed);
    }

    public static String encodeResponse(PluginHostOperationBroker.Response response) {
        Map<String,Object> root=new LinkedHashMap<>();
        root.put("protocol","syntax.plugin/1");
        root.put("type","response");
        root.put("protocol","syntax.plugin/1");
        root.put("type","response");
        root.put("id",response.requestId);
        root.put("ok",response.ok);
        if(response.ok) root.put("result",response.result);
        else {
            Map<String,Object> error=new LinkedHashMap<>();
            error.put("code",response.errorCode);
            error.put("message",response.errorMessage);
            root.put("error",error);
        }
        StringBuilder out=new StringBuilder();
        write(root,out,0,new int[]{0});
        if(out.toString().getBytes(StandardCharsets.UTF_8).length>MAX_MESSAGE_BYTES)
            throw new IllegalArgumentException("Response size");
        return out.toString();
    }

    public static String encodeEvent(String event, Map<String,Object> params) {
        if(event==null || !event.matches("lifecycle\\.(start|stop|permission_changed|host_state_changed|update_pending)") || params==null)
            throw new IllegalArgumentException("Invalid lifecycle event");
        Map<String,Object> root=new LinkedHashMap<>();
        root.put("protocol","syntax.plugin/1");root.put("type","event");
        root.put("event",event);root.put("params",params);
        StringBuilder out=new StringBuilder();write(root,out,0,new int[]{0});
        if(out.toString().getBytes(StandardCharsets.UTF_8).length>MAX_MESSAGE_BYTES)throw new IllegalArgumentException("Event size");
        return out.toString();
    }

    public static Request parseRequest(String text) {
        if(text==null)throw new IllegalArgumentException("Null message");
        try {
            java.nio.ByteBuffer encoded=StandardCharsets.UTF_8.newEncoder().onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT).encode(java.nio.CharBuffer.wrap(text));
            byte[] bytes=new byte[encoded.remaining()];encoded.get(bytes);return parseRequest(bytes);
        } catch(CharacterCodingException invalid) { throw new IllegalArgumentException("Invalid Unicode message"); }
    }

    private static void write(Object value,StringBuilder out,int depth,int[] count) {
        if(depth>MAX_DEPTH || ++count[0]>MAX_MEMBERS) throw new IllegalArgumentException("Response bounds");
        if(value==null){out.append("null");return;}
        if(value instanceof Boolean || value instanceof Integer || value instanceof Long){out.append(value);return;}
        if(value instanceof Double){
            double n=(Double)value;if(!Double.isFinite(n))throw new IllegalArgumentException("Non-finite number");
            out.append(value);return;
        }
        if(value instanceof String){quote((String)value,out);return;}
        if(value instanceof Map){
            out.append('{');boolean first=true;
            for(Map.Entry<?,?> e:((Map<?,?>)value).entrySet()){
                if(!(e.getKey() instanceof String))throw new IllegalArgumentException("Object key");
                if(!first)out.append(',');first=false;quote((String)e.getKey(),out);out.append(':');
                write(e.getValue(),out,depth+1,count);
            }out.append('}');return;
        }
        if(value instanceof List){
            out.append('[');boolean first=true;
            for(Object item:(List<?>)value){if(!first)out.append(',');first=false;write(item,out,depth+1,count);}
            out.append(']');return;
        }
        throw new IllegalArgumentException("Unsupported JSON value");
    }
    private static void quote(String s,StringBuilder out){
        for(int i=0;i<s.length();i++) {
            char c=s.charAt(i);
            if(Character.isHighSurrogate(c)) { if(i+1>=s.length()||!Character.isLowSurrogate(s.charAt(++i))) throw new IllegalArgumentException("Invalid Unicode"); }
            else if(Character.isLowSurrogate(c)) throw new IllegalArgumentException("Invalid Unicode");
        }
        out.append('"');
        for(int i=0;i<s.length();i++){
            char c=s.charAt(i);
            switch(c){
                case '"':out.append("\\\"");break;case '\\':out.append("\\\\");break;
                case '\b':out.append("\\b");break;case '\f':out.append("\\f");break;
                case '\n':out.append("\\n");break;case '\r':out.append("\\r");break;
                case '\t':out.append("\\t");break;
                default:if(c<0x20)out.append(String.format("\\u%04x",(int)c));else out.append(c);
            }
        }out.append('"');
    }

    private static final class Parser {
        final String s;int pos,members;
        Parser(String s){this.s=s;}
        void space(){while(pos<s.length()&&(s.charAt(pos)==' '||s.charAt(pos)=='\n'||s.charAt(pos)=='\r'||s.charAt(pos)=='\t'))pos++;}
        Object value(int depth){
            if(depth>MAX_DEPTH||++members>MAX_MEMBERS)throw bad();
            space();if(pos>=s.length())throw bad();char c=s.charAt(pos);
            if(c=='{')return object(depth+1);if(c=='[')return array(depth+1);
            if(c=='"')return string();if(c=='t'&&literal("true"))return Boolean.TRUE;
            if(c=='f'&&literal("false"))return Boolean.FALSE;if(c=='n'&&literal("null"))return null;
            if(c=='-'||(c>='0'&&c<='9'))return number();throw bad();
        }
        Map<String,Object> object(int depth){
            pos++;space();Map<String,Object> map=new LinkedHashMap<>();
            if(take('}'))return Collections.unmodifiableMap(map);
            while(true){space();if(pos>=s.length()||s.charAt(pos)!='"')throw bad();
                String key=string();if(map.containsKey(key))throw new IllegalArgumentException("Duplicate JSON key");
                space();if(!take(':'))throw bad();map.put(key,value(depth));space();
                if(take('}'))return Collections.unmodifiableMap(map);if(!take(','))throw bad();
            }
        }
        List<Object> array(int depth){
            pos++;space();List<Object> list=new ArrayList<>();if(take(']'))return Collections.unmodifiableList(list);
            while(true){if(list.size()>=MAX_MEMBERS)throw bad();list.add(value(depth));space();
                if(take(']'))return Collections.unmodifiableList(list);if(!take(','))throw bad();}
        }
        String string(){
            if(!take('"'))throw bad();StringBuilder out=new StringBuilder();
            while(pos<s.length()){
                char c=s.charAt(pos++);if(c=='"')return out.toString();
                if(c<0x20)throw bad();
                if(c=='\\'){
                    if(pos>=s.length())throw bad();char e=s.charAt(pos++);
                    switch(e){case '"':out.append('"');break;case '\\':out.append('\\');break;
                        case '/':out.append('/');break;case 'b':out.append('\b');break;case 'f':out.append('\f');break;
                        case 'n':out.append('\n');break;case 'r':out.append('\r');break;case 't':out.append('\t');break;
                        case 'u':char u=hex();if(Character.isHighSurrogate(u)){
                            if(pos+2>s.length()||s.charAt(pos++)!='\\'||s.charAt(pos++)!='u')throw bad();
                            char low=hex();if(!Character.isLowSurrogate(low))throw bad();out.append(u).append(low);
                        }else if(Character.isLowSurrogate(u))throw bad();else out.append(u);break;
                        default:throw bad();}
                }else if(Character.isHighSurrogate(c)){
                    if(pos>=s.length()||!Character.isLowSurrogate(s.charAt(pos)))throw bad();
                    out.append(c).append(s.charAt(pos++));
                }else if(Character.isLowSurrogate(c))throw bad();else out.append(c);
                if(out.length()>MAX_MESSAGE_BYTES)throw bad();
            }throw bad();
        }
        char hex(){if(pos+4>s.length())throw bad();int n=0;for(int i=0;i<4;i++){
            char c=s.charAt(pos++);int d=Character.digit(c,16);if(d<0)throw bad();n=(n<<4)|d;}return(char)n;}
        Object number(){
            int start=pos;if(take('-')&&pos>=s.length())throw bad();
            if(take('0')){if(pos<s.length()&&Character.isDigit(s.charAt(pos)))throw bad();}
            else{if(pos>=s.length()||s.charAt(pos)<'1'||s.charAt(pos)>'9')throw bad();while(pos<s.length()&&Character.isDigit(s.charAt(pos)))pos++;}
            boolean decimal=false;if(take('.')){decimal=true;int p=pos;while(pos<s.length()&&Character.isDigit(s.charAt(pos)))pos++;if(p==pos)throw bad();}
            if(pos<s.length()&&(s.charAt(pos)=='e'||s.charAt(pos)=='E')){decimal=true;pos++;if(pos<s.length()&&(s.charAt(pos)=='+'||s.charAt(pos)=='-'))pos++;int p=pos;while(pos<s.length()&&Character.isDigit(s.charAt(pos)))pos++;if(p==pos)throw bad();}
            String n=s.substring(start,pos);try{
                if(!decimal){long l=Long.parseLong(n);return l>=Integer.MIN_VALUE&&l<=Integer.MAX_VALUE?(Object)(int)l:l;}
                double d=Double.parseDouble(n);if(!Double.isFinite(d))throw bad();return d;
            }catch(NumberFormatException invalid){throw bad();}
        }
        boolean literal(String expected){if(s.startsWith(expected,pos)){pos+=expected.length();return true;}return false;}
        boolean take(char c){if(pos<s.length()&&s.charAt(pos)==c){pos++;return true;}return false;}
        IllegalArgumentException bad(){return new IllegalArgumentException("Malformed or out-of-bounds JSON");}
    }
}
