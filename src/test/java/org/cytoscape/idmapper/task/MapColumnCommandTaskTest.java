package org.cytoscape.idmapper.task;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/*
 * #%L
 * Cytoscape idmapper (org.cytoscape.idmapper.task)
 * $Id:$
 * $HeadURL:$
 * %%
 * Copyright (C) 2010 - 2018 The Cytoscape Consortium
 * %%
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as 
 * published by the Free Software Foundation, either version 2.1 of the 
 * License, or (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Lesser Public License for more details.
 * 
 * You should have received a copy of the GNU General Lesser Public 
 * License along with this program.  If not, see
 * <http://www.gnu.org/licenses/lgpl-2.1.html>.
 * #L%
 */

/**
 * CYTOSCAPE-13003: the map column command says what it did, and fails when nothing could be mapped.
 */
public class MapColumnCommandTaskTest {

	@Test
	public void testNoMatchMessage() {
		assertEquals("None of the 331 identifiers in column name could be mapped from Ensembl to SGD for species "
				+ "Human. Check the species and source database.",
				MapColumnCommandTask.noMatchMessage(331, "name", "Ensembl", "SGD", "Human"));
	}

	@Test
	public void testResultText() {
		assertEquals("Mapped 320 of 331 identifiers in column name from Ensembl to SGD, in the new column SGD",
				MapColumnCommandTask.resultText("SGD", 320, 11, "name", "Ensembl", "SGD"));
	}

	@Test
	public void testResultJson() {
		assertEquals("{\"new column\": \"SGD\", \"mapped\": 320, \"unmapped\": 11}",
				MapColumnCommandTask.resultJson("SGD", 320, 11));
	}

	@Test
	public void testResultJsonEscapesTheName() {
		assertEquals("{\"new column\": \"a \\\"b\\\"\", \"mapped\": 1, \"unmapped\": 0}",
				MapColumnCommandTask.resultJson("a \"b\"", 1, 0));
	}
}
