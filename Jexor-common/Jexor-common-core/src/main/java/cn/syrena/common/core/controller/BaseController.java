package cn.syrena.common.core.controller;

import cn.hutool.core.collection.CollectionUtil;
import cn.syrena.common.core.domain.R;
import cn.syrena.common.core.domain.TableDataInfo;
import com.github.pagehelper.PageInfo;

import java.util.List;

public class BaseController {
    public R<Void> toR(int rows) {
        return rows > 0 ? R.ok() : R.fail();
    }

    public R<Void> toR(boolean result) {
        return result ? R.ok() : R.fail();
    }

    public TableDataInfo getTableDataInfo(List<?> list) {
        if (CollectionUtil.isEmpty(list)) {
            return TableDataInfo.empty();
        }
        long total = new PageInfo<>(list).getTotal();// 获取符合条件查询的总数
        return TableDataInfo.success(list, total);
    }
}
