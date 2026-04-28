package org.jeecg.modules.managesystem.controller;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.query.QueryRuleEnum;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.managesystem.entity.EngProjectLedger;
import org.jeecg.modules.managesystem.entity.ProjectInitiation;
import org.jeecg.modules.managesystem.service.IEngProjectLedgerService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.system.entity.SysUser;
import org.jeecg.modules.system.service.ISysUserService;
import org.jeecg.modules.workflow.flow.entity.StartProcessDTO;
import org.jeecg.modules.workflow.flow.entity.StartProcessReturnDTO;
import org.jeecg.modules.workflow.flow.entity.bo.CompleteTaskBo;
import org.jeecg.modules.workflow.flow.entity.bo.StartProcessBo;
import org.jeecg.modules.workflow.flow.service.IFlwTaskService;
import org.jeecg.modules.workflow.flow.service.WorkflowService;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.apache.shiro.authz.annotation.RequiresPermissions;

 /**
 * @Description: 工程管理系统-计划项目台账
 * @Author: jeecg-boot
 * @Date:   2025-07-28
 * @Version: V1.0
 */
@Tag(name="工程管理系统-计划项目台账")
@RestController
@RequestMapping("/managesystem/engProjectLedger")
@Slf4j
public class EngProjectLedgerController extends JeecgController<EngProjectLedger, IEngProjectLedgerService> {
	@Autowired
	private IEngProjectLedgerService engProjectLedgerService;
	@Autowired
	private WorkflowService workflowService;
	@Autowired
	private IFlwTaskService flwTaskService;
	@Autowired
	private ISysUserService sysUserService;
	/**
	 * 分页列表查询
	 *
	 * @param engProjectLedger
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "工程管理系统-计划项目台账-分页列表查询")
	@Operation(summary="工程管理系统-计划项目台账-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<EngProjectLedger>> queryPageList(EngProjectLedger engProjectLedger,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {

        Map<String, QueryRuleEnum> customeRuleMap = new HashMap<>();
        customeRuleMap.put("approvalStatus", QueryRuleEnum.LIKE_WITH_OR);
        QueryWrapper<EngProjectLedger> queryWrapper = QueryGenerator.initQueryWrapper(engProjectLedger, req.getParameterMap(),customeRuleMap);
//		queryWrapper.eq("plan_logo", req.getParameter("planLogo"));
		Page<EngProjectLedger> page = new Page<EngProjectLedger>(pageNo, pageSize);
		IPage<EngProjectLedger> pageList = engProjectLedgerService.page(page, queryWrapper);
		for(EngProjectLedger item : pageList.getRecords()) {
			if("waiting".equals(item.getProcessState())){
				item.setProcessState("待审核");
			}else if("finish".equals(item.getProcessState())){
				item.setProcessState("已完成");
			}else if("draft".equals(item.getProcessState())){
				item.setProcessState("草稿");
			}else if("cancel".equals(item.getProcessState())){
				item.setProcessState("已撤销");
			}else if("invalid".equals(item.getProcessState())){
				item.setProcessState("已作废");
			}else if("back".equals(item.getProcessState())){
				item.setProcessState("已退回");
			}else if("termination".equals(item.getProcessState())){
				item.setProcessState("已终止");
			}
		}
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param engProjectLedger
	 * @return
	 */
	@AutoLog(value = "工程管理系统-计划项目台账-添加")
	@Operation(summary="工程管理系统-计划项目台账-添加")
	@RequiresPermissions("engprojectledger:eng_project_ledger:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody EngProjectLedger engProjectLedger) {
		try {
			QueryWrapper<EngProjectLedger> queryWrapper = new QueryWrapper<>();
			queryWrapper.eq("planned_project_num", engProjectLedger.getPlannedProjectNum());

			long count = engProjectLedgerService.count(queryWrapper);
			if (count > 0) {
				return Result.error("计划项目编号已存在，请重新输入");
			}

//			engProjectLedger.setPlanLogo("1");

			engProjectLedgerService.save(engProjectLedger);

			//启动工作流
			StartProcessBo startProcessBo = new StartProcessBo();
			startProcessBo.setBusinessId(engProjectLedger.getId());
			startProcessBo.setFlowCode("leave11");
			StartProcessReturnDTO startProcessReturnDTO = flwTaskService.startWorkFlow(startProcessBo);

			CompleteTaskBo completeTaskBo = new CompleteTaskBo();
			completeTaskBo.setTaskId(startProcessReturnDTO.getTaskId());
			boolean workProcess = flwTaskService.completeTask(completeTaskBo);

			return Result.OK("添加成功！");

		} catch (Exception e) {
			log.error("添加失败", e);

			if (e.getMessage().contains("Duplicate entry") ||
					e.getMessage().contains("唯一约束") ||
					e.getMessage().contains("Duplicate key")) {
				return Result.error("计划项目编号已存在，请重新输入");
			}

			return Result.error("添加失败：" + e.getMessage());
		}
	}

	/**
	 *  编辑
	 *
	 * @param engProjectLedger
	 * @return
	 */
	@AutoLog(value = "工程管理系统-计划项目台账-编辑")
	@Operation(summary="工程管理系统-计划项目台账-编辑")
	@RequiresPermissions("engprojectledger:eng_project_ledger:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody EngProjectLedger engProjectLedger) {
		try{
			QueryWrapper<EngProjectLedger> queryWrapper = new QueryWrapper<>();
			queryWrapper.eq("planned_project_num", engProjectLedger.getPlannedProjectNum());
			queryWrapper.ne("id", engProjectLedger.getId()); // 排除自身

			long count = engProjectLedgerService.count(queryWrapper);

			if (count > 0) {
				return Result.error("计划项目编号已存在，请重新输入");
			}
			engProjectLedgerService.updateById(engProjectLedger);
			return Result.OK("编辑成功!");
		}catch (Exception e){
			log.error("编辑失败", e);

			// 捕获数据库唯一约束异常
			if (e.getMessage().contains("Duplicate entry") ||
					e.getMessage().contains("唯一约束") ||
					e.getMessage().contains("Duplicate key")) {
				return Result.error("计划项目编号已存在，请重新输入");
			}

			return Result.error("编辑失败：" + e.getMessage());
		}


	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "工程管理系统-计划项目台账-通过id删除")
	@Operation(summary="工程管理系统-计划项目台账-通过id删除")
	@RequiresPermissions("engprojectledger:eng_project_ledger:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		engProjectLedgerService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "工程管理系统-计划项目台账-批量删除")
	@Operation(summary="工程管理系统-计划项目台账-批量删除")
	@RequiresPermissions("engprojectledger:eng_project_ledger:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.engProjectLedgerService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "工程管理系统-计划项目台账-通过id查询")
	@Operation(summary="工程管理系统-计划项目台账-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<EngProjectLedger> queryById(@RequestParam(name="id",required=true) String id) {
		EngProjectLedger engProjectLedger = engProjectLedgerService.getById(id);
		if(engProjectLedger==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(engProjectLedger);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param engProjectLedger
    */
    @RequiresPermissions("engprojectledger:eng_project_ledger:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, EngProjectLedger engProjectLedger) {
        return super.exportXls(request, engProjectLedger, EngProjectLedger.class, "工程管理系统-计划项目台账");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("engprojectledger:eng_project_ledger:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, EngProjectLedger.class);
    }

}
