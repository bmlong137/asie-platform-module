package com.inteligr8.alfresco.asie;

import java.io.IOException;

import org.antlr.runtime.tree.Tree;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

public class TreeSerializer extends StdSerializer<Tree> {
	
	private static final long serialVersionUID = -2714782538361726878L;

	public TreeSerializer() {
		super(Tree.class);
	}

	public TreeSerializer(Class<Tree> type) {
		super(type);
	}
	
	public TreeSerializer(JavaType type) {
		super(type);
	}
	
	@Override
	public void serialize(Tree value, JsonGenerator gen, SerializerProvider provider) throws IOException {
		gen.writeStartObject();
		if (value.getText() != null)
			gen.writeStringField("text", value.getText());
		
		if (value.getChildCount() > 0) {
			gen.writeArrayFieldStart("children");
			for (int c = 0; c < value.getChildCount(); c++)
				gen.writeObject(value.getChild(c));
			gen.writeEndArray();
		}
		
		gen.writeEndObject();
	}

}
