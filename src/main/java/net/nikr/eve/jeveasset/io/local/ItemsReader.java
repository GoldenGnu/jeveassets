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

package net.nikr.eve.jeveasset.io.local;

import java.util.HashMap;
import java.util.Map;
import net.nikr.eve.jeveasset.data.sde.IndustryMaterial;
import net.nikr.eve.jeveasset.data.sde.Item;
import net.nikr.eve.jeveasset.data.sde.ReprocessedMaterial;
import net.nikr.eve.jeveasset.io.shared.FileUtil;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;


public final class ItemsReader extends AbstractXmlReader<Boolean> {

	private final Map<Integer, Item> items;

	public ItemsReader(Map<Integer, Item> items) {
		this.items = items;
	}

	public static void load(Map<Integer, Item> items) {
		ItemsReader reader = new ItemsReader(items);
		reader.read("Items Updates", FileUtil.getPathItemsUpdates(), AbstractXmlReader.XmlType.DYNAMIC_BACKUP);
		reader.read("Items", FileUtil.getPathItems(), AbstractXmlReader.XmlType.STATIC);
	}

	@Override
	protected Boolean parse(Element element) throws XmlException {
		parseItems(element);
		return true;
	}

	@Override
	protected Boolean failValue() {
		return false;
	}

	@Override
	protected Boolean doNotExistValue() {
		return false;
	}

	private void parseItems(final Element element) throws XmlException {
		NodeList nodes = element.getElementsByTagName("row");
		Map<Integer, Integer> blueprints = new HashMap<>();
		Map<Integer, Integer> formulas = new HashMap<>();
		for (int i = 0; i < nodes.getLength(); i++) {
			Element itemElement = (Element) nodes.item(i);
			Item item = parseItem(itemElement);
			parseMaterials(itemElement, item);
			parseManufacturing(itemElement, item);
			parseReaction(itemElement, item);
			items.put(item.getTypeID(), item);
			if (item.isBlueprint()) {
				blueprints.put(item.getTypeID(), item.getProductTypeID());
			}
			if (item.isFormula()) {
				formulas.put(item.getTypeID(), item.getProductTypeID());
			}
		}
		for (Map.Entry<Integer, Integer> entry : blueprints.entrySet()) {
			Item item = items.get(entry.getValue());
			if (item != null) {
				item.addBlueprintID(entry.getKey());
			}
		}
		for (Map.Entry<Integer, Integer> entry : formulas.entrySet()) {
			Item item = items.get(entry.getValue());
			if (item != null) {
				item.addFormulaID(entry.getKey());
			}
		}
	}

	private Item parseItem(final Node node) throws XmlException {
		int id = getInt(node, "id");
		String version = getStringOptional(node, "version");
		if (haveAttribute(node, "empty")) {
			return new Item(id, version);
		}
		String name = getString(node, "name");
		String group = getString(node, "group");
		String category = getString(node, "category");
		long basePrice = getLong(node, "price");
		float volume = getFloat(node, "volume");
		float packagedVolume = getFloatNotNull(node, "packagedvolume", volume);
		float capacity = getFloatNotNull(node, "capacity", 0f);
		int meta = getInt(node, "meta");
		String tech = getString(node, "tech");
		boolean marketGroup = getBoolean(node, "marketgroup");
		int portion = getInt(node, "portion");
		int product = getIntNotNull(node, "product", 0);
		int productQuantity = getIntNotNull(node, "productquantity", 1);
		String slot = getStringOptional(node, "slot");
		String chargeSize = getChargeSize(getIntOptional(node, "charges"));
		Integer skillRank = getIntOptional(node, "skill");
		return new Item(id, name, group, category, basePrice, volume, packagedVolume, capacity, meta, tech, marketGroup, portion, product, productQuantity, slot, chargeSize, skillRank, version);
	}

	private void parseMaterials(final Element element, final Item item) throws XmlException {
		NodeList nodes = element.getElementsByTagName("material");
		for (int i = 0; i < nodes.getLength(); i++) {
			parseMaterial(nodes.item(i), item);
		}
	}

	private void parseMaterial(final Node node, final Item item) throws XmlException {
		int id = getInt(node, "id");
		int quantity = getInt(node, "quantity");
		int portionSize = getInt(node, "portionsize");
		item.addReprocessedMaterial(new ReprocessedMaterial(id, quantity, portionSize));
	}

	private void parseManufacturing(final Element element, final Item item) throws XmlException {
		NodeList nodes = element.getElementsByTagName("mfg");
		for (int i = 0; i < nodes.getLength(); i++) {
			IndustryMaterial material = parseIndustryMaterial(nodes.item(i));
			item.addManufacturingMaterial(material);
		}
	}

	private void parseReaction(final Element element, final Item item) throws XmlException {
		NodeList nodes = element.getElementsByTagName("rxn");
		for (int i = 0; i < nodes.getLength(); i++) {
			IndustryMaterial material = parseIndustryMaterial(nodes.item(i));
			item.addReactionMaterial(material);
		}
	}

	private IndustryMaterial parseIndustryMaterial(final Node node) throws XmlException {
		int typeID = getInt(node, "id");
		int quantity = getInt(node, "q");
		return new IndustryMaterial(typeID, quantity);
	}

	public static String getChargeSize(Integer chargeSize) {
		if (chargeSize == null) {
			return null;
		}
		switch (chargeSize) {
			case 1:
				return "Small";
			case 2:
				return "Medium";
			case 3:
				return "Large";
			case 4:
				return "Extra Large";
			default:
				return "Unknown (" + chargeSize + ")";
		}
	}
}
