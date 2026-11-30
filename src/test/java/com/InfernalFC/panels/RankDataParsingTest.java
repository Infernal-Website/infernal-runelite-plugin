package com.InfernalFC.panels;

import com.InfernalFC.models.RankData;
import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import org.junit.Assert;
import org.junit.Test;

public class RankDataParsingTest
{
	private RankData[] load() throws Exception
	{
		try (Reader reader = new InputStreamReader(getClass().getResourceAsStream("/ranks-sample.json"), StandardCharsets.UTF_8))
		{
			return new Gson().fromJson(reader, RankData[].class);
		}
	}

	@Test
	public void parsesApiShapeWithNulls() throws Exception
	{
		RankData[] ranks = load();
		Assert.assertEquals(2, ranks.length);
		Assert.assertEquals("Trialist", ranks[0].getName());
		Assert.assertTrue(ranks[0].getItems().length > 0);
		Assert.assertEquals(0, ranks[0].getHerblore());
	}

	@Test
	public void ranksPanelButtonNamesExistInApi() throws Exception
	{
		RankData[] ranks = load();
		Assert.assertNotNull(RanksPanel.findRank(ranks, "Trialist"));
		Assert.assertNull(RanksPanel.findRank(ranks, "Trial"));
	}
}
