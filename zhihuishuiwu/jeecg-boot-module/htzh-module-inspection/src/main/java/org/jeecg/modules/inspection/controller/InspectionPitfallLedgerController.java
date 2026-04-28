package org.jeecg.modules.inspection.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.inspection.entity.InspectionPitfallLedger;
import org.jeecg.modules.inspection.service.IInspectionPitfallLedgerService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.modules.system.entity.SysDepart;
import org.jeecg.modules.system.service.ISysDepartService;
import org.jeecg.modules.workflow.flow.entity.StartProcessReturnDTO;
import org.jeecg.modules.workflow.flow.entity.bo.CompleteTaskBo;
import org.jeecg.modules.workflow.flow.entity.bo.StartProcessBo;
import org.jeecg.modules.workflow.flow.service.IFlwTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.apache.shiro.authz.annotation.RequiresPermissions;

 /**
 * @Description: 隐患台账
 * @Author: jeecg-boot
 * @Date:   2025-07-16
 * @Version: V1.0
 */
@Tag(name="隐患台账")
@RestController
@RequestMapping("/inspection/inspectionPitfallLedger")
@Slf4j
public class InspectionPitfallLedgerController extends JeecgController<InspectionPitfallLedger, IInspectionPitfallLedgerService> {
	@Autowired
	private IInspectionPitfallLedgerService inspectionPitfallLedgerService;

	 @Autowired
	 private ISysDepartService sysDepartService;

	 @Autowired
	 private IFlwTaskService flwTaskService ;
	
	/**
	 * 分页列表查询
	 *
	 * @param inspectionPitfallLedger
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "隐患台账-分页列表查询")
	@Operation(summary="隐患台账-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<InspectionPitfallLedger>> queryPageList(InspectionPitfallLedger inspectionPitfallLedger,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<InspectionPitfallLedger> queryWrapper = QueryGenerator.initQueryWrapper(inspectionPitfallLedger, req.getParameterMap());
		Page<InspectionPitfallLedger> page = new Page<InspectionPitfallLedger>(pageNo, pageSize);
		IPage<InspectionPitfallLedger> pageList = inspectionPitfallLedgerService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param inspectionPitfallLedger
	 * @return
	 */
	@AutoLog(value = "隐患台账-添加")
	@Operation(summary="隐患台账-添加")
	@RequiresPermissions("inspection:inspection_pitfall_ledger:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody InspectionPitfallLedger inspectionPitfallLedger) {
		if (inspectionPitfallLedger.getUrgencyStatus() == null || inspectionPitfallLedger.getUrgencyStatus().isEmpty()) {
			inspectionPitfallLedger.setUrgencyStatus("0");
		}
		final SysDepart depart = sysDepartService.getDepartById(inspectionPitfallLedger.getDiscoveryUnitId());
		inspectionPitfallLedger.setDiscoveryUnitName(depart.getDepartName());
		inspectionPitfallLedgerService.save(inspectionPitfallLedger);
		StartProcessBo bo =new StartProcessBo();
		bo.setBusinessId(inspectionPitfallLedger.getId());
		bo.setFlowCode("leave1");
		final StartProcessReturnDTO returnDTO = flwTaskService.startWorkFlow(bo);
		Long taskId = returnDTO.getTaskId();
		CompleteTaskBo completeTaskBo = new CompleteTaskBo();
		completeTaskBo.setTaskId(taskId);
		flwTaskService.completeTask(completeTaskBo);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param inspectionPitfallLedger
	 * @return
	 */
	@AutoLog(value = "隐患台账-编辑")
	@Operation(summary="隐患台账-编辑")
	@RequiresPermissions("inspection:inspection_pitfall_ledger:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody InspectionPitfallLedger inspectionPitfallLedger) {
		final SysDepart depart = sysDepartService.getDepartById(inspectionPitfallLedger.getDiscoveryUnitId());
		inspectionPitfallLedger.setDiscoveryUnitName(depart.getDepartName());
		inspectionPitfallLedgerService.updateById(inspectionPitfallLedger);
		StartProcessBo bo =new StartProcessBo();
		bo.setBusinessId(inspectionPitfallLedger.getId());
		bo.setFlowCode("leave1");
		final StartProcessReturnDTO returnDTO = flwTaskService.startWorkFlow(bo);
		Long taskId = returnDTO.getTaskId();
		CompleteTaskBo completeTaskBo = new CompleteTaskBo();
		completeTaskBo.setTaskId(taskId);
		flwTaskService.completeTask(completeTaskBo);
		return Result.OK("编辑成功!");
	}

	 /**
	  *  转维修工单
	  *
	  * @param inspectionPitfallLedger
	  * @return
	  */
	 @AutoLog(value = "隐患台账-转维修工单")
	 @Operation(summary="隐患台账-转维修工单")
	 @RequiresPermissions("inspection:inspection_pitfall_ledger:transferRepair")
	 @RequestMapping(value = "/transferRepair", method = {RequestMethod.PUT,RequestMethod.POST})
	 public Result<String> transferRepair(@RequestBody InspectionPitfallLedger inspectionPitfallLedger) {
		 inspectionPitfallLedgerService.transferRepair(inspectionPitfallLedger);
		 return Result.OK("转维修工单成功!");
	 }

	 /**
	  *  待整改：将隐患状态改为待整改
	  */
	 @AutoLog(value = "隐患台账-待整改")
	 @Operation(summary="隐患台账-待整改")
	 @RequestMapping(value = "/setPendingRectify", method = {RequestMethod.PUT,RequestMethod.POST})
	 public Result<String> setPendingRectify(@RequestBody InspectionPitfallLedger inspectionPitfallLedger) {
		 InspectionPitfallLedger ledger = inspectionPitfallLedgerService.getById(inspectionPitfallLedger.getId());
		 if (ledger == null) {
			 return Result.error("未找到对应数据");
		 }
		 ledger.setPitfallState("2");
		 inspectionPitfallLedgerService.updateById(ledger);
		 return Result.OK("待整改成功!");
	 }
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "隐患台账-通过id删除")
	@Operation(summary="隐患台账-通过id删除")
	@RequiresPermissions("inspection:inspection_pitfall_ledger:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		inspectionPitfallLedgerService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "隐患台账-批量删除")
	@Operation(summary="隐患台账-批量删除")
	@RequiresPermissions("inspection:inspection_pitfall_ledger:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.inspectionPitfallLedgerService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "隐患台账-通过id查询")
	@Operation(summary="隐患台账-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<InspectionPitfallLedger> queryById(@RequestParam(name="id",required=true) String id) {
		InspectionPitfallLedger inspectionPitfallLedger = inspectionPitfallLedgerService.getById(id);
		if(inspectionPitfallLedger==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(inspectionPitfallLedger);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param inspectionPitfallLedger
    */
    @RequiresPermissions("inspection:inspection_pitfall_ledger:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, InspectionPitfallLedger inspectionPitfallLedger) {
        return super.exportXls(request, inspectionPitfallLedger, InspectionPitfallLedger.class, "隐患台账");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("inspection:inspection_pitfall_ledger:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, InspectionPitfallLedger.class);
    }

}
