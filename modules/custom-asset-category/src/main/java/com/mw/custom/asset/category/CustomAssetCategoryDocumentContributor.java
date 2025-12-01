package com.mw.custom.asset.category;

import com.liferay.asset.entry.rel.model.AssetEntryAssetCategoryRel;
import com.liferay.asset.entry.rel.service.AssetEntryAssetCategoryRelLocalService;
import com.liferay.asset.kernel.model.AssetCategory;
import com.liferay.asset.kernel.model.AssetEntry;
import com.liferay.asset.kernel.service.AssetCategoryLocalService;
import com.liferay.asset.kernel.service.AssetEntryLocalService;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.model.BaseModel;
import com.liferay.portal.kernel.search.Document;
import com.liferay.portal.kernel.search.DocumentContributor;
import com.liferay.portal.kernel.search.Field;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.ListUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.kernel.util.Validator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;


/**
 * @author Michael Wall
 */
@Component(immediate = true, service = DocumentContributor.class)
public class CustomAssetCategoryDocumentContributor implements DocumentContributor {

	@Override
	public void contribute(Document document, BaseModel baseModel) {
		String className = document.get(Field.ENTRY_CLASS_NAME);
		long classPK = GetterUtil.getLong(document.get(Field.ENTRY_CLASS_PK));
		
		_log.info(String.format("Contributing %s:%s", className, classPK));
		
		AssetEntry entry = _assetEntryLocalService.fetchEntry(className, classPK);

		if (entry == null) {
			return;
		}
		
		List<AssetCategory> assetCategoriesTemp = _assetCategoryLocalService.getCategories(className, classPK);
		
		for (AssetCategory assetCategoryTemp: assetCategoriesTemp) {
			_log.info(assetCategoryTemp.getName());
		}
		
		_log.info("className: " + className + ", classPK: " + classPK + ", assetCategoriesTemp: " + assetCategoriesTemp.size());

		List<AssetCategory> assetCategories = _getAssetCategoriesByEntryId(entry.getEntryId());

		_log.info("className: " + className + ", classPK: " + classPK + ", assetCategories: " + assetCategories.size());
		
		for (AssetCategory assetCategory: assetCategories) {
			_log.info(assetCategory.getName());
		}
		
		if (assetCategoriesTemp.size() != assetCategories.size()) {
			_log.info("SIZE DIFFERENCE FOUND FOR className: " + className + ", classPK: " + classPK);
		}
		
		long[] assetCategoryIds = ListUtil.toLongArray(assetCategories, AssetCategory.CATEGORY_ID_ACCESSOR);

		document.addKeyword(Field.ASSET_CATEGORY_IDS, assetCategoryIds);

		addAssetCategoryTitles(document, Field.ASSET_CATEGORY_TITLES, assetCategories);
	}

	protected void addAssetCategoryTitles(Document document, String field, List<AssetCategory> assetCategories) {

		Map<Locale, List<String>> assetCategoryTitles = new HashMap<>();

		for (AssetCategory assetCategory : assetCategories) {
			Map<Locale, String> titleMap = assetCategory.getTitleMap();

			for (Map.Entry<Locale, String> entry : titleMap.entrySet()) {
				String title = entry.getValue();

				if (Validator.isNull(title)) {
					continue;
				}

				Locale locale = entry.getKey();

				List<String> titles = assetCategoryTitles.computeIfAbsent(locale, k -> new ArrayList<>());

				titles.add(StringUtil.toLowerCase(title));
			}
		}

		for (Map.Entry<Locale, List<String>> entry : assetCategoryTitles.entrySet()) {

			Locale locale = entry.getKey();

			List<String> titles = entry.getValue();

			String[] titlesArray = titles.toArray(new String[0]);

			document.addText(field.concat(StringPool.UNDERLINE).concat(locale.toString()), titlesArray);
		}
	}
	
	private List<AssetCategory> _getAssetCategoriesByEntryId(long assetEntryId) {

		List<AssetEntryAssetCategoryRel> assetEntryAssetCategoryRels = _assetEntryAssetCategoryRelLocalService.getAssetEntryAssetCategoryRelsByAssetEntryId(assetEntryId);

		List<AssetCategory> categories = new ArrayList<>();

		for (AssetEntryAssetCategoryRel assetEntryAssetCategoryRel : assetEntryAssetCategoryRels) {

			AssetCategory category = _assetCategoryLocalService.fetchAssetCategory(assetEntryAssetCategoryRel.getAssetCategoryId());

			if (category != null) {
				categories.add(category);
			}
		}

		return categories;
	}
	
	@Reference
	protected AssetEntryLocalService _assetEntryLocalService;
	
	@Reference
	protected AssetCategoryLocalService _assetCategoryLocalService;
	
	@Reference
	protected AssetEntryAssetCategoryRelLocalService _assetEntryAssetCategoryRelLocalService;
	
	private static final Log _log = LogFactoryUtil.getLog(CustomAssetCategoryDocumentContributor.class);
}