package org.cytoscape.idmapper.internal;

import static org.junit.Assert.assertEquals;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import org.cytoscape.idmapper.Species;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import com.sun.net.httpserver.HttpServer;

public class BridgeDbIdMapperTest {

	private HttpServer server;
	private BridgeDbIdMapper mapper;

	/** Starts a service that knows organisms by common and latin name, and maps every id to the Entrez gene 1. */
	@Before
	public void startService() throws Exception {
		Set<String> organisms = new HashSet<>(Arrays.asList(Species.latinNames()));
		organisms.addAll(Arrays.asList(Species.commonNames()));
		server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
		server.createContext("/", exchange -> {
			String organism = exchange.getRequestURI().getPath().split("/")[1];
			String id = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
			byte[] body = (id + "\tEnsembl\tS:Q90X48,L:1\n").getBytes(StandardCharsets.UTF_8);
			exchange.sendResponseHeaders(organisms.contains(organism) ? 200 : 404, body.length);
			exchange.getResponseBody().write(body);
			exchange.close();
		});
		server.start();
		mapper = new BridgeDbIdMapper("http://" + server.getAddress().getHostString() + ":" + server.getAddress().getPort());
	}

	@After
	public void stopService() {
		server.stop(0);
	}

	@Test
	public void testAllSpecies() {
		for (Species species : Species.values()) {
			mapper.map(Collections.singleton("id"), "En", "L", species.name(), species.name());
			assertEquals(species.name(), Collections.singleton("id"), mapper.getMatchedIds());
		}
	}
}
