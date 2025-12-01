package com.mw.custom.search.pre.filter;

import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.search.BooleanClauseOccur;
import com.liferay.portal.kernel.search.SearchContext;
import com.liferay.portal.kernel.search.filter.BooleanFilter;
import com.liferay.portal.kernel.search.filter.RangeTermFilter;
import com.liferay.portal.search.spi.model.query.contributor.ModelPreFilterContributor;
import com.liferay.portal.search.spi.model.registrar.ModelSearchSettings;

import java.util.Calendar;

import org.osgi.service.component.annotations.Component;

@Component(
immediate = true, property = "indexer.class.name=com.liferay.document.library.kernel.model.DLFileEntry",
service = ModelPreFilterContributor.class)
public class CustomDocumentSearchPreFilterContributor implements ModelPreFilterContributor {

	@Override
	public void contribute(BooleanFilter preFilter, ModelSearchSettings modelSearchSettings,
		SearchContext searchContext) {
		
		// Temporary implementation...
		Calendar cal = Calendar.getInstance();
		
		cal.set(Calendar.YEAR, 2025);
		cal.set(Calendar.MONTH, 10); //Zero based
		cal.set(Calendar.DAY_OF_MONTH, 1);
		
		long fromTimestamp = cal.getTimeInMillis();
        
        RangeTermFilter rangeTermFilter = new RangeTermFilter(
        	    "modified_sortable",
        	    true,   // includesLower
        	    true,   // includesUpper (irrelevant since upperBound is null)
        	    String.valueOf(fromTimestamp),  // lowerBound
        	    null    // upperBound => no upper limit
        	);
        
        preFilter.add(rangeTermFilter, BooleanClauseOccur.MUST);

	}
	
	private static Log _log = LogFactoryUtil.getLog(CustomDocumentSearchPreFilterContributor.class);	
}