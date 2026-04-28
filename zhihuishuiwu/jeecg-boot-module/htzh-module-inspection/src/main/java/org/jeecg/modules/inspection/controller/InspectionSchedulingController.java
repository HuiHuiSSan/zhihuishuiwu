package org.jeecg.modules.inspection.controller;

import java.util.Arrays;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.inspection.entity.InspectionDropProject;
import org.jeecg.modules.inspection.entity.InspectionScheduling;
import org.jeecg.modules.inspection.entity.InspectionScheduling;
import org.jeecg.modules.inspection.entity.InspectionSchedulingUser;
import org.jeecg.modules.inspection.mapper.InspectionSchedulingUserMapper;
import org.jeecg.modules.inspection.service.IInspectionSchedulingService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.apache.shiro.authz.annotation.RequiresPermissions;

 /**
 * @Description: 排班管理
 * @Author: jeecg-boot
 * @Date:   2025-07-14
 * @Version: V1.0
 */
@Tag(name="排班管理")
@RestController
@RequestMapping("/inspection/inspectionScheduling")
@Slf4j
public class InspectionSchedulingController extends JeecgController<InspectionScheduling, IInspectionSchedulingService> {
	@Autowired
	private IInspectionSchedulingService inspectionSchedulingService;

	@Autowired
	private InspectionSchedulingUserMapper userMapper;
	
	/**
	 * 分页列表查询
	 *
	 * @param inspectionScheduling
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "排班管理-分页列表查询")
	@Operation(summary="排班管理-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<InspectionScheduling>> queryPageList(InspectionScheduling inspectionScheduling,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<InspectionScheduling> queryWrapper = QueryGenerator.initQueryWrapper(inspectionScheduling, req.getParameterMap());
		Page<InspectionScheduling> page = new Page<InspectionScheduling>(pageNo, pageSize);
		final IPage<InspectionScheduling> schedulingPage = inspectionSchedulingService.page(page, queryWrapper);
		if (schedulingPage.getRecords().size()>0) {
			for (int i = 0; i < schedulingPage.getRecords().size(); i++) {
				InspectionSchedulingUser user = new InspectionSchedulingUser();
				user.setSchedulingId(schedulingPage.getRecords().get(i).getId());
				final List<InspectionSchedulingUser> dataList = userMapper.getDataList(user);
				schedulingPage.getRecords().get(i).setUserList(dataList);
			}
		}
		IPage<InspectionScheduling> pageList = schedulingPage;
		return Result.OK(pageList);
	}

	 /**
	  * 我的值班列表
	  */
	 @AutoLog(value = "我的值班列表")
	 @Operation(summary="我的值班列表")
	 @GetMapping(value = "/getMyDutyList")
	 public Result<?> getMyDutyList(
			 @RequestParam(name = "userId", required = false) String userId,
			 @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
			 @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize
	 ) {
		 try {
			 Page<InspectionScheduling> page = new Page<>(pageNo, pageSize);
			 // 创建查询对象并设置userId
			 InspectionScheduling queryParams = new InspectionScheduling();
			 queryParams.setUserId(userId);

			 IPage<InspectionScheduling> pageList = inspectionSchedulingService.getMyDutyList(page, queryParams);
			 return Result.OK(pageList);
		 } catch (Exception e) {
			 log.error("我的值班列表", e);
			 return Result.error("我的值班列表获取失败: " + e.getMessage());
		 }
	 }
	
	/**
	 *   添加
	 *
	 * @param inspectionScheduling
	 * @return
	 */
	@AutoLog(value = "排班管理-添加")
	@Operation(summary="排班管理-添加")
	@RequiresPermissions("inspection:inspection_scheduling:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody InspectionScheduling inspectionScheduling) {
		inspectionSchedulingService.save(inspectionScheduling);
		final List<InspectionSchedulingUser> userList = inspectionScheduling.getUserList();
		if (userList.size()>0) {
			for (int i = 0; i < userList.size(); i++) {
				InspectionSchedulingUser user = new InspectionSchedulingUser();
				user.setSchedulingId(inspectionScheduling.getId());
				user.setUserId(userList.get(i).getUserId());
				user.setDutyType(userList.get(i).getDutyType());
				user.setUserNickName(userList.get(i).getUserNickName());
				user.setUserPhone(userList.get(i).getUserPhone());
				user.setDeptId(userList.get(i).getDeptId());
				user.setDeptName(userList.get(i).getDeptName());
				user.setDeptParentId(userList.get(i).getDeptParentId());
				userMapper.insert(user);
			}
		}
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param inspectionScheduling
	 * @return
	 */
	@AutoLog(value = "排班管理-编辑")
	@Operation(summary="排班管理-编辑")
	@RequiresPermissions("inspection:inspection_scheduling:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody InspectionScheduling inspectionScheduling) {
		inspectionSchedulingService.updateById(inspectionScheduling);
		userMapper.deleteBySchedulingId(inspectionScheduling.getId());
		final List<InspectionSchedulingUser> userList = inspectionScheduling.getUserList();
		if (userList.size()>0) {
			for (int i = 0; i < userList.size(); i++) {
				InspectionSchedulingUser user = new InspectionSchedulingUser();
				user.setSchedulingId(inspectionScheduling.getId());
				user.setUserId(userList.get(i).getUserId());
				user.setDutyType(userList.get(i).getDutyType());
				user.setUserNickName(userList.get(i).getUserNickName());
				user.setUserPhone(userList.get(i).getUserPhone());
				user.setDeptId(userList.get(i).getDeptId());
				user.setDeptName(userList.get(i).getDeptName());
				user.setDeptParentId(userList.get(i).getDeptParentId());
				userMapper.insert(user);
			}
		}
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "排班管理-通过id删除")
	@Operation(summary="排班管理-通过id删除")
	@RequiresPermissions("inspection:inspection_scheduling:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		inspectionSchedulingService.removeById(id);
		userMapper.deleteBySchedulingId(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "排班管理-批量删除")
	@Operation(summary="排班管理-批量删除")
	@RequiresPermissions("inspection:inspection_scheduling:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.inspectionSchedulingService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "排班管理-通过id查询")
	@Operation(summary="排班管理-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<InspectionScheduling> queryById(@RequestParam(name="id",required=true) String id) {
		InspectionScheduling inspectionScheduling = inspectionSchedulingService.getById(id);
		if(inspectionScheduling==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(inspectionScheduling);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param inspectionScheduling
    */
    @RequiresPermissions("inspection:inspection_scheduling:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, InspectionScheduling inspectionScheduling) {
        return super.exportXls(request, inspectionScheduling, InspectionScheduling.class, "排班管理");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("inspection:inspection_scheduling:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, InspectionScheduling.class);
    }

}
