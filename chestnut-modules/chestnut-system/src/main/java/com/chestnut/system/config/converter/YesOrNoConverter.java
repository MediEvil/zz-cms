package com.chestnut.system.config.converter;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.converters.ReadConverterContext;
import com.alibaba.excel.converters.WriteConverterContext;
import com.alibaba.excel.metadata.data.WriteCellData;

public class YesOrNoConverter implements Converter<String> {
    public static final String YES = "Y";

    public static final String NO = "N";
    @Override
    public WriteCellData<?> convertToExcelData(WriteConverterContext<String> context) throws Exception {
        return new WriteCellData<>(YES.equals(context.getValue())?YES:NO);
    }

    @Override
    public String convertToJavaData(ReadConverterContext<?> context) throws Exception {
        String stringValue = context.getReadCellData().getStringValue();
        if(YES.equals(stringValue)){
            return YES;
        }
        return NO;
    }
}
