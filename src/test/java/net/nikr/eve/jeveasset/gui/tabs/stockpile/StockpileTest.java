/*
 * Copyright 2009-2026 Contributors (see credits.txt)
 *
 * This file is part of jEveAssets.
 *
 * jEveAssets is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or (at your option) any later version.
 *
 * jEveAssets is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with jEveAssets; if not, write to the Free Software
 * Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301, USA.
 *
 */

package net.nikr.eve.jeveasset.gui.tabs.stockpile;

import ca.odell.glazedlists.EventList;
import ch.qos.logback.classic.Level;
import java.util.Collections;
import net.nikr.eve.jeveasset.TestUtil;
import net.nikr.eve.jeveasset.data.profile.ProfileData;
import net.nikr.eve.jeveasset.data.profile.ProfileManager;
import net.nikr.eve.jeveasset.data.sde.Item;
import net.nikr.eve.jeveasset.data.sde.MyLocation;
import net.nikr.eve.jeveasset.data.settings.ManufacturingSettings.ManufacturingFacility;
import net.nikr.eve.jeveasset.data.settings.ManufacturingSettings.ManufacturingRigs;
import net.nikr.eve.jeveasset.data.settings.ManufacturingSettings.ManufacturingSecurity;
import net.nikr.eve.jeveasset.data.settings.ManufacturingSettings.ReactionRigs;
import net.nikr.eve.jeveasset.data.settings.ManufacturingSettings.ReactionSecurity;
import net.nikr.eve.jeveasset.data.settings.Settings;
import net.nikr.eve.jeveasset.gui.shared.table.EventListManager;
import net.nikr.eve.jeveasset.gui.tabs.stockpile.Stockpile.StockpileFilter;
import net.nikr.eve.jeveasset.gui.tabs.stockpile.Stockpile.StockpileFilter.StockpileContainer;
import net.nikr.eve.jeveasset.gui.tabs.stockpile.Stockpile.StockpileFilter.StockpileFlag;
import net.nikr.eve.jeveasset.gui.tabs.stockpile.Stockpile.StockpileItem;
import net.nikr.eve.jeveasset.gui.tabs.stockpile.Stockpile.StockpileItemMaterial;
import net.nikr.eve.jeveasset.gui.tabs.stockpile.Stockpile.StockpileTotal;
import net.nikr.eve.jeveasset.io.shared.ApiIdConverter;
import static org.junit.Assert.*;
import org.junit.Test;


public class StockpileTest extends TestUtil {

	private ProfileManager profileManager;
	private ProfileData profileData;

	public ProfileManager getProfileManager() {
		if (profileManager == null) {
			profileManager = new ProfileManager();
		}
		return profileManager;
	}

	public ProfileData getProfileData() {
		if (profileData == null) {
			setLoggingLevel(Level.OFF);
			profileData = new ProfileData(getProfileManager());
			profileData.updateEventLists();
			setLoggingLevel(Level.INFO);
		}
		return profileData;
	}

	@Test
	public void testSomeMethod() {
		StockpileFilter filter = new StockpileFilter(MyLocation.create(0),
				false, //Exclude
				Collections.singletonList(new StockpileFlag(0, true)),
				Collections.singletonList(new StockpileContainer("Container", false)),
				Collections.singletonList(0L),
				null, //JobsDaysLess
				null, //JobsDaysMore
				true, true, true, true, true, true, true, true, true, true, true);
		Stockpile stockpile = new Stockpile("Name", null, Collections.singletonList(filter), 1, false);
		StockpileItem item1 = new StockpileItem(stockpile, new Item(0), 0, 0, false);
		StockpileItem item2 = new StockpileItem(stockpile, new Item(0), 0, 0, false);
		StockpileTotal total1 = new StockpileTotal(stockpile);
		StockpileTotal total2 = new StockpileTotal(stockpile);
		assertEquals(item1.compareTo(item2), item2.compareTo(item2), 0);
		assertEquals(total1.compareTo(total2), total2.compareTo(total1), 0);
		assertEquals(0, total1.compareTo(total2), 0);
		assertEquals(0, item1.compareTo(item2), 0);
	}

	@Test
	public void testSylramicFibersReactionFormula_Rxn() {
		double multiplier = 12001;
		int typeID = 46208; //Sylramic Fibers Reaction Formula;
		double countMinimum = 2.0;
		int roundPerRuns = 0;
		int formulaRecursiveLevel = 1; 
		ReactionRigs rigsReactions = ReactionRigs.NONE;
		ReactionSecurity securityReactions = ReactionSecurity.NULLSEC;
		EventList<StockpileItem> eventList = createRxn(multiplier, typeID, countMinimum, roundPerRuns, formulaRecursiveLevel, rigsReactions, securityReactions);
		expectedSylramicFibers(eventList, 11, false);
	}

	@Test
	public void testSylramicFibersReactionFormula_Rxn_Subpile() {
		double multiplier = 12001;
		int typeID = 46208; //Sylramic Fibers Reaction Formula;
		double countMinimum = 2.0;
		double subpileCountMinimum = 1.0;
		int roundPerRuns = 0;
		int formulaRecursiveLevel = 1; 
		ReactionRigs rigsReactions = ReactionRigs.NONE;
		ReactionSecurity securityReactions = ReactionSecurity.NULLSEC;
		EventList<StockpileItem> eventList = createRxnSubpile(multiplier, typeID, countMinimum, subpileCountMinimum, roundPerRuns, formulaRecursiveLevel, rigsReactions, securityReactions);
		expectedSylramicFibers(eventList, 23, false);
	}

	@Test
	public void testSylramicFibersReactionFormula_Rxn_M24002() {
		double multiplier = 24002;
		int typeID = 46208; //Sylramic Fibers Reaction Formula;
		double countMinimum = 1.0;
		double subpileCountMinimum = 1.0;
		int roundPerRuns = 0;
		int formulaRecursiveLevel = 1; 
		ReactionRigs rigsReactions = ReactionRigs.NONE;
		ReactionSecurity securityReactions = ReactionSecurity.NULLSEC;
		EventList<StockpileItem> eventList = createRxnSubpile(multiplier, typeID, countMinimum, subpileCountMinimum, roundPerRuns, formulaRecursiveLevel, rigsReactions, securityReactions);
		expectedSylramicFibers(eventList, 23, false);
	}

	@Test
	public void testSylramicFibersReactionFormula_Rxn_T24002() {
		double multiplier = 1;
		int typeID = 46208; //Sylramic Fibers Reaction Formula;
		double countMinimum = 24002.0;
		double subpileCountMinimum = 1.0;
		int roundPerRuns = 0;
		int formulaRecursiveLevel = 1; 
		ReactionRigs rigsReactions = ReactionRigs.NONE;
		ReactionSecurity securityReactions = ReactionSecurity.NULLSEC;
		EventList<StockpileItem> eventList = createRxnSubpile(multiplier, typeID, countMinimum, subpileCountMinimum, roundPerRuns, formulaRecursiveLevel, rigsReactions, securityReactions);
		expectedSylramicFibers(eventList, 23, false);
	}

	@Test
	public void testSylramicFibersReactionFormula_Rxn_S24002() {
		double multiplier = 1;
		int typeID = 46208; //Sylramic Fibers Reaction Formula;
		double countMinimum = 1.0;
		double subpileCountMinimum = 24002.0;
		int roundPerRuns = 0;
		int formulaRecursiveLevel = 1; 
		ReactionRigs rigsReactions = ReactionRigs.NONE;
		ReactionSecurity securityReactions = ReactionSecurity.NULLSEC;
		EventList<StockpileItem> eventList = createRxnSubpile(multiplier, typeID, countMinimum, subpileCountMinimum, roundPerRuns, formulaRecursiveLevel, rigsReactions, securityReactions);
		expectedSylramicFibers(eventList, 23, true);
	}

	@Test
	public void testSylramicFibersReactionFormula_Rxn_S2M12001() {
		double multiplier = 12001.0;
		int typeID = 46208; //Sylramic Fibers Reaction Formula;
		double countMinimum = 1.0;
		double subpileCountMinimum = 2.0;
		int roundPerRuns = 0;
		int formulaRecursiveLevel = 1; 
		ReactionRigs rigsReactions = ReactionRigs.NONE;
		ReactionSecurity securityReactions = ReactionSecurity.NULLSEC;
		EventList<StockpileItem> eventList = createRxnSubpile(multiplier, typeID, countMinimum, subpileCountMinimum, roundPerRuns, formulaRecursiveLevel, rigsReactions, securityReactions);
		expectedSylramicFibers(eventList, 23, true);
	}

	private void expectedSylramicFibers(EventList<StockpileItem> eventList, int expectedCount, boolean subOnly) {
		setLoggingLevel(Level.OFF);
		assertEquals(expectedCount, eventList.size());
		int found = 0;
		for (StockpileItem stockpileItem : eventList) {
			if (subOnly && stockpileItem.getStockpile().getSubpiles().isEmpty()) { //Not sub
				found++;
				continue;
			}
			if (stockpileItem.isTotal()) {
				found++;
			}
			if (stockpileItem.getNeededTypeID() == 16678) { //Sylramic Fibers
				//assertEquals("Sylramic Fibers", 2, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("Sylramic Fibers", 24002, stockpileItem.getCountMinimumMultiplied());
				found++;

				//24002 Target > 6000 per run = 5 runs
			}
			
			if (stockpileItem.getNeededTypeID() == 4247) { //Helium Fuel Block
				//assertEquals(1, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("Helium Fuel Block", 25, stockpileItem.getCountMinimumMultiplied());
				found++;

				//5 runs > 5 per run = 25
			}
			if (stockpileItem.getNeededTypeID() == 16660) { //Ceramic Powder
				//assertEquals(1, stockpileItem.getCountMinimum(), 0.0000001);
				//assertEquals("Ceramic Powder", 500, stockpileItem.getCountMinimumMultiplied());
				//assertEquals("Ceramic Powder", 501, stockpileItem.getCountMinimumMultiplied());
				long countMinimum = stockpileItem.getCountMinimumMultiplied();
				assertTrue("Ceramic Powder was " + countMinimum + " expected 500 or 501", countMinimum == 500 || countMinimum == 501);
				found++;

				//500 Target > 200 per run > 3 Runs
			}
			if (stockpileItem.getNeededTypeID() == 4246) { //Hydrogen Fuel Block
				//assertEquals(1, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("Hydrogen Fuel Block", 15, stockpileItem.getCountMinimumMultiplied());
				found++;

				//3 runs > 5 per run = 15
			}
			if (stockpileItem.getNeededTypeID() == 16635) { //Evaporite Deposits
				//assertEquals(1, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("Evaporite Deposits", 300, stockpileItem.getCountMinimumMultiplied());
				found++;

				//3 runs > 100 per run = 300
			}
			if (stockpileItem.getNeededTypeID() == 16636) { //Silicates
				//assertEquals(1, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("Silicates", 300, stockpileItem.getCountMinimumMultiplied());
				found++;

				//3 runs > 100 per run = 300
			}
			if (stockpileItem.getNeededTypeID() == 16665) { //Hexite
				//assertEquals(1, stockpileItem.getCountMinimum(), 0.0000001);
				//assertEquals("Hexite", 500, stockpileItem.getCountMinimumMultiplied());
				//assertEquals("Hexite", 501, stockpileItem.getCountMinimumMultiplied());
				long countMinimum = stockpileItem.getCountMinimumMultiplied();
				assertTrue("Hexite was " + countMinimum + " expected 500 or 501", countMinimum == 500 || countMinimum == 501);
				found++;

				//500 Target > 200 per run > 3 Runs
			}
			if (stockpileItem.getNeededTypeID() == 4051) { //Nitrogen Fuel Block
				//assertEquals(1, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("Nitrogen Fuel Block", 15, stockpileItem.getCountMinimumMultiplied());

				//3 runs > 5 per run = 15
				found++;
			}
			if (stockpileItem.getNeededTypeID() == 16641) { //Chromium
				//assertEquals(1, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("Chromium", 300, stockpileItem.getCountMinimumMultiplied());
				found++;

				//3 runs > 100 per run = 300
			}
			if (stockpileItem.getNeededTypeID() == 16644) { //Platinum
				//assertEquals(1, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("Platinum", 300, stockpileItem.getCountMinimumMultiplied());
				found++;

				//3 runs > 100 per run = 300
			}
		}
		assertEquals(expectedCount, found);
	}

	@Test
	public void testMaledictionBlueprint_Mfg() {
		double multiplier = 1.0;
		int typeID = 11187; //Malediction Blueprint;
		double countMinimum = 5.0;
		int roundPerRuns = 0;
		int bluepirntRecursiveLevel = 1; 
		ManufacturingFacility facility = ManufacturingFacility.STATION;
		ManufacturingRigs rigs = ManufacturingRigs.NONE;
		ManufacturingSecurity security = ManufacturingSecurity.HIGHSEC;
		EventList<StockpileItem> eventList = createMfg(multiplier, typeID, countMinimum, roundPerRuns, bluepirntRecursiveLevel, facility, rigs, security);
		expectedMaledictionBlueprint(eventList, 27, false);
	}

	@Test
	public void testMaledictionBlueprint_Mfg_Sub() {
		double multiplier = 1.0;
		int typeID = 11187; //Malediction Blueprint;
		double countMinimum = 5.0;
		double subpileCountMinimum = 1.0;
		int roundPerRuns = 0;
		int bluepirntRecursiveLevel = 1; 
		ManufacturingFacility facility = ManufacturingFacility.STATION;
		ManufacturingRigs rigs = ManufacturingRigs.NONE;
		ManufacturingSecurity security = ManufacturingSecurity.HIGHSEC;
		EventList<StockpileItem> eventList = createMfgSubpile(multiplier, typeID, countMinimum, subpileCountMinimum, roundPerRuns, bluepirntRecursiveLevel, facility, rigs, security);
		expectedMaledictionBlueprint(eventList, 55, false);
	}

	@Test
	public void testMaledictionBlueprint_Mfg_SubCount() {
		double multiplier = 1.0;
		int typeID = 11187; //Malediction Blueprint;
		double countMinimum = 1.0;
		double subpileCountMinimum = 5.0;
		int roundPerRuns = 0;
		int bluepirntRecursiveLevel = 1; 
		ManufacturingFacility facility = ManufacturingFacility.STATION;
		ManufacturingRigs rigs = ManufacturingRigs.NONE;
		ManufacturingSecurity security = ManufacturingSecurity.HIGHSEC;
		EventList<StockpileItem> eventList = createMfgSubpile(multiplier, typeID, countMinimum, subpileCountMinimum, roundPerRuns, bluepirntRecursiveLevel, facility, rigs, security);
		expectedMaledictionBlueprint(eventList, 55, true);
	}

	private void expectedMaledictionBlueprint(EventList<StockpileItem> eventList, int expectedCount, boolean subOnly) {
		assertEquals(expectedCount, eventList.size());
		int found = 0;
		for (StockpileItem stockpileItem : eventList) {
			if (subOnly && stockpileItem.getStockpile().getSubpiles().isEmpty()) { //Not sub
				found++;
				continue;
			}
			if (stockpileItem.isTotal()) {
				found++;
				continue;
			}
			if (stockpileItem.getNeededTypeID() == 11186) { //Malediction Blueprint (Mfg)
				//assertEquals("Sylramic Fibers", 2, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("Malediction", 5, stockpileItem.getCountMinimumMultiplied());
				found++;

				//5 Target > 1 per run = 5 runs
			}
			if (stockpileItem.getNeededTypeID() == 11549) {  //Antimatter Reactor Unit (Mfg) 
				//assertEquals("Sylramic Fibers", 2, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("Antimatter Reactor Unit", 25, stockpileItem.getCountMinimumMultiplied());
				found++;

				//???
			}
			if (stockpileItem.getNeededTypeID() == 589) {  //Executioner Blueprint (Mfg)
				//assertEquals("Sylramic Fibers", 2, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("Executioner", 5, stockpileItem.getCountMinimumMultiplied());
				found++;

				//???
			}
			if (stockpileItem.getNeededTypeID() == 11532) {  //Fusion Thruster Blueprint (Mfg)
				//assertEquals("Sylramic Fibers", 2, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("Fusion Thruster", 225, stockpileItem.getCountMinimumMultiplied());
				found++;

				//???
			}
			if (stockpileItem.getNeededTypeID() == 11557) {  //Linear Shield Emitter Blueprint (Mfg)
				//assertEquals("Sylramic Fibers", 2, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("Linear Shield Emitter", 115, stockpileItem.getCountMinimumMultiplied());
				found++;

				//???
			}
			if (stockpileItem.getNeededTypeID() == 11539) {  //Nanoelectrical Microprocessor Blueprint (Mfg)
				//assertEquals("Sylramic Fibers", 2, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("Nanoelectrical Microprocessor", 600, stockpileItem.getCountMinimumMultiplied());
				found++;

				//???
			}
			if (stockpileItem.getNeededTypeID() == 11478) {  //R.A.M.- Starship Tech Blueprint (Mfg)
				//assertEquals("Sylramic Fibers", 2, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("R.A.M.- Starship Tech", 5, stockpileItem.getCountMinimumMultiplied());
				found++;

				//???
			}
			if (stockpileItem.getNeededTypeID() == 11537) {  //Radar Sensor Cluster Blueprint (Mfg)
				//assertEquals("Sylramic Fibers", 2, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("Radar Sensor Cluster", 150, stockpileItem.getCountMinimumMultiplied());
				found++;

				//???
			}
			if (stockpileItem.getNeededTypeID() == 11554) {  //Tesseract Capacitor Unit Blueprint (Mfg)
				//assertEquals("Sylramic Fibers", 2, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("Tesseract Capacitor Unit", 375, stockpileItem.getCountMinimumMultiplied());
				found++;

				//???
			}
			if (stockpileItem.getNeededTypeID() == 11543) {  //Tungsten Carbide Armor Plate Blueprint (Mfg)
				//assertEquals("Sylramic Fibers", 2, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("Tungsten Carbide Armor Plate", 2250, stockpileItem.getCountMinimumMultiplied());
				found++;

				//???
			}
			if (stockpileItem.getNeededTypeID() == 11399) {  //Morphite
				//assertEquals("Sylramic Fibers", 2, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("Morphite", 40, stockpileItem.getCountMinimumMultiplied());
				found++;

				//???
			}
			if (stockpileItem.getNeededTypeID() == 3828) {  //Construction Blocks
				//assertEquals("Sylramic Fibers", 2, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("Construction Blocks", 75, stockpileItem.getCountMinimumMultiplied());
				found++;

				//???
			}
			if (stockpileItem.getNeededTypeID() == 36) {  //Mexallon
				//assertEquals("Sylramic Fibers", 2, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("Mexallon", 12722, stockpileItem.getCountMinimumMultiplied());
				found++;

				//???
			}
			if (stockpileItem.getNeededTypeID() == 34) {  //Tritanium
				//assertEquals("Sylramic Fibers", 2, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("Tritanium", 160556, stockpileItem.getCountMinimumMultiplied());
				found++;

				//???
			}
			if (stockpileItem.getNeededTypeID() == 37) {  //Isogen
				//assertEquals("Sylramic Fibers", 2, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("Isogen", 2582, stockpileItem.getCountMinimumMultiplied());
				found++;

				//???
			}
			if (stockpileItem.getNeededTypeID() == 35) {  //Pyerite
				//assertEquals("Sylramic Fibers", 2, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("Pyerite", 30444, stockpileItem.getCountMinimumMultiplied());
				found++;

				//???
			}
			if (stockpileItem.getNeededTypeID() == 16681) {  //Nanotransistors
				//assertEquals("Sylramic Fibers", 2, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("Nanotransistors", 1725, stockpileItem.getCountMinimumMultiplied());
				found++;

				//???
			}
			if (stockpileItem.getNeededTypeID() == 16672) {  //Tungsten Carbide
				//assertEquals("Sylramic Fibers", 2, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("Tungsten Carbide", 128305, stockpileItem.getCountMinimumMultiplied());
				found++;

				//???
			}
			if (stockpileItem.getNeededTypeID() == 16682) {  //Hypersynaptic Fibers
				//assertEquals("Sylramic Fibers", 2, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("Hypersynaptic Fibers", 300, stockpileItem.getCountMinimumMultiplied());
				found++;

				//???
			}
			if (stockpileItem.getNeededTypeID() == 17317) {  //Fermionic Condensates
				//assertEquals("Sylramic Fibers", 2, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("Fermionic Condensates", 50, stockpileItem.getCountMinimumMultiplied());
				found++;

				//???
			}
			if (stockpileItem.getNeededTypeID() == 16678) {  //Sylramic Fibers
				//assertEquals("Sylramic Fibers", 2, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("Sylramic Fibers", 25785, stockpileItem.getCountMinimumMultiplied());
				found++;

				//???
			}
			if (stockpileItem.getNeededTypeID() == 33360) {  // Terahertz Metamaterials
				//assertEquals("Sylramic Fibers", 2, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("Terahertz Metamaterials", 1950, stockpileItem.getCountMinimumMultiplied());
				found++;

				//???
			}
			if (stockpileItem.getNeededTypeID() == 16680) {  //Phenolic Composites
				//assertEquals("Sylramic Fibers", 2, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("Phenolic Composites", 4275, stockpileItem.getCountMinimumMultiplied());
				found++;

				//???
			}
			if (stockpileItem.getNeededTypeID() == 16679) {  //Fullerides
				//assertEquals("Sylramic Fibers", 2, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("Fullerides", 4125, stockpileItem.getCountMinimumMultiplied());
				found++;

				//???
			}
			if (stockpileItem.getNeededTypeID() == 38) {  //Nocxium
				//assertEquals("Sylramic Fibers", 2, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("Nocxium", 36, stockpileItem.getCountMinimumMultiplied());
				found++;

				//???
			}
			if (stockpileItem.getNeededTypeID() == 16683) {  //Ferrogel
				//assertEquals("Sylramic Fibers", 2, stockpileItem.getCountMinimum(), 0.0000001);
				assertEquals("Ferrogel", 340, stockpileItem.getCountMinimumMultiplied());
				found++;

				//???
			}
		}
		assertEquals(expectedCount, found);
	}

	private EventList<StockpileItem> createMfg(double multiplier, int typeID, double countMinimum, int roundPerRuns, int blueprintRecursiveLevel, ManufacturingFacility facility, ManufacturingRigs rigs, ManufacturingSecurity security) {
		StockpileFilter filter = getStockpileFilter();

		Stockpile stockpile = new Stockpile("Malediction", null, Collections.singletonList(filter), multiplier, false);
		Item mfgItem = ApiIdConverter.getItem(typeID);
		StockpileItemMaterial item = new StockpileItemMaterial(stockpile, mfgItem, mfgItem.getProductTypeID(), countMinimum, false, roundPerRuns, true, blueprintRecursiveLevel, 0, 0, true, facility, rigs, security);
		stockpile.add(item);

		Settings.get().getStockpiles().clear();
		Settings.get().getStockpiles().add(stockpile);

		StockpileData stockpileData = new StockpileData(getProfileManager(), getProfileData());
		
		EventList<StockpileItem> eventList = EventListManager.create();
		stockpileData.updateData(eventList);
		return eventList;
	}

	private EventList<StockpileItem> createMfgSubpile(double multiplier, int typeID, double countMinimum, double subpileCountMinimum, int roundPerRuns, int blueprintRecursiveLevel, ManufacturingFacility facility, ManufacturingRigs rigs, ManufacturingSecurity security) {
		StockpileFilter filter = getStockpileFilter();

		Stockpile stockpile = new Stockpile("Malediction", null, Collections.singletonList(filter), multiplier, false);
		Item mfgItem = ApiIdConverter.getItem(typeID);
		StockpileItemMaterial item = new StockpileItemMaterial(stockpile, mfgItem, mfgItem.getProductTypeID(), countMinimum, false, roundPerRuns, true, blueprintRecursiveLevel, 0, 0, true, facility, rigs, security);
		stockpile.add(item);

		Stockpile subpile = new Stockpile("Malediction Sub", null, Collections.singletonList(filter), multiplier, false);

		Settings.get().getStockpiles().clear();
		Settings.get().getStockpiles().add(stockpile);
		Settings.get().getStockpiles().add(subpile);

		subpile.getSubpiles().clear();
		subpile.getSubpiles().put(stockpile, subpileCountMinimum);
		stockpile.addSubpileLink(subpile);

		StockpileData stockpileData = new StockpileData(getProfileManager(), getProfileData());
		
		EventList<StockpileItem> eventList = EventListManager.create();
		stockpileData.updateData(eventList);
		return eventList;
	}

	private EventList<StockpileItem> createRxn(double multiplier, int typeID, double countMinimum, int roundPerRuns, int formulaRecursiveLevel, ReactionRigs rigsReactions, ReactionSecurity securityReactions) {
		StockpileFilter filter = getStockpileFilter();

		Stockpile stockpile = new Stockpile("Sylramic Fibers", null, Collections.singletonList(filter), multiplier, false);
		Item rxnItem = ApiIdConverter.getItem(typeID); //Sylramic Fibers Reaction Formula
		StockpileItemMaterial item = new StockpileItemMaterial(stockpile, rxnItem, rxnItem.getProductTypeID(), countMinimum, false, roundPerRuns, true, formulaRecursiveLevel, true, rigsReactions, securityReactions);
		stockpile.add(item);

		Settings.get().getStockpiles().clear();
		Settings.get().getStockpiles().add(stockpile);

		StockpileData stockpileData = new StockpileData(getProfileManager(), getProfileData());
		
		EventList<StockpileItem> eventList = EventListManager.create();
		stockpileData.updateData(eventList);

		return eventList;
	}

	private EventList<StockpileItem> createRxnSubpile(double multiplier, int typeID, double countMinimum, double subpileCountMinimum, int roundPerRuns, int formulaRecursiveLevel, ReactionRigs rigsReactions, ReactionSecurity securityReactions) {
		StockpileFilter filter = getStockpileFilter();

		Stockpile stockpile = new Stockpile("Sylramic Fibers", null, Collections.singletonList(filter), multiplier, false);
		Item rxnItem = ApiIdConverter.getItem(typeID); //Sylramic Fibers Reaction Formula
		StockpileItemMaterial item = new StockpileItemMaterial(stockpile, rxnItem, rxnItem.getProductTypeID(), countMinimum, false, roundPerRuns, true, formulaRecursiveLevel, true, rigsReactions, securityReactions);
		stockpile.add(item);

		Stockpile subpile = new Stockpile("Sylramic Fibers Sub", null, Collections.singletonList(filter), multiplier, false);

		Settings.get().getStockpiles().clear();
		Settings.get().getStockpiles().add(stockpile);
		Settings.get().getStockpiles().add(subpile);
		
		subpile.getSubpiles().clear();
		subpile.getSubpiles().put(stockpile, subpileCountMinimum);
		stockpile.addSubpileLink(subpile);
	
		StockpileData stockpileData = new StockpileData(getProfileManager(), getProfileData());
		
		EventList<StockpileItem> eventList = EventListManager.create();
		stockpileData.updateData(eventList);

		return eventList;
	}

	private StockpileFilter getStockpileFilter() {
		return new StockpileFilter(MyLocation.create(0),
				false, //Exclude
				Collections.singletonList(new StockpileFlag(0, true)),
				Collections.singletonList(new StockpileContainer("Container", false)),
				Collections.singletonList(0L),
				null, //JobsDaysLess
				null, //JobsDaysMore
				true, true, true, true, true, true, true, true, true, true, true);
	}
}
